"""Build the optional shader variant from an installed, pinned pack."""
import hashlib
import pathlib
import tempfile
import zipfile

p = pathlib.Path('game/shaderpacks')
source = p / 'ComplementaryUnbound_r5.10.1.zip'
target = p / 'Cave-TEST.zip'
if hashlib.sha256(source.read_bytes()).hexdigest() != '1e0f191d15966f70f5369217a61230b2d6b13975921503ff6dd1cd9f7d2759c4':
    raise SystemExit('Expected the original Complementary Unbound 5.10.1 archive.')
if target.exists():
    raise SystemExit('Cave-TEST.zip already exists. Move it aside before rebuilding.')

changes={
 'program/deferred1.glsl': [('if (z0 > cloudZCheck)', 'if (ccEnclosed == 0 && z0 > cloudZCheck)')],
 'program/composite1.glsl': [('color += GetRainbow(', 'if (ccEnclosed == 0) color += GetRainbow('),('volumetricEffect = GetVolumetricLight(', 'if (ccEnclosed == 0) volumetricEffect = GetVolumetricLight(')],
 'lib/lighting/mainLighting.glsl':[('if (shadowMult.r > 0.00001)', 'if (ccEnclosed >= 2) shadowMult = vec3(0.0);\n        if (shadowMult.r > 0.00001)')]}

with tempfile.TemporaryDirectory(dir=p) as temp:
    staged = pathlib.Path(temp) / target.name
    seen = set()
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(staged, 'w', zipfile.ZIP_DEFLATED) as dst:
        for name in src.namelist():
            data = src.read(name)
            key = name.removeprefix('shaders/')
            if key in changes:
                seen.add(key)
                token = b'void main()' if key.startswith('program') else b'void DoLighting('
                if token not in data:
                    raise ValueError(key)
                data = data.replace(token, b'#ifndef CC_DECLARED\n#define CC_DECLARED\nuniform int ccEnclosed;\n#endif\n' + token, 1)
                for old, new in changes[key]:
                    if old.encode() not in data:
                        raise ValueError(key)
                    data = data.replace(old.encode(), new.encode(), 1)
            dst.writestr(name, data)
    if seen != changes.keys():
        raise ValueError('Missing shader programs')
    with zipfile.ZipFile(staged) as check:
        if check.testzip():
            raise ValueError('Corrupt shader archive')
    staged.replace(target)
