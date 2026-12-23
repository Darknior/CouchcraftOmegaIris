"""Draw the separate scene comparisons from their per-phase CSV files."""
import csv
from pathlib import Path
from statistics import mean
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
root=Path(__file__).parent
def read(name):
    with (root/(name+'.csv')).open() as source:
        return list(csv.DictReader(source))
caves=read('caves')
menus=read('menus')
def menu(api,k,m):
    return float(next(r['approx_fps'] for r in menus if r['api']==api and r['phase']==str(k+1) and r['run']=='menu'+str(m)))
def cave(api,k,m):
    vals=[float(r['fps']) for r in caves if r['api']==api and r['scene']==str(k) and r['mode']==str(3*m)]
    assert len(vals)==2
    return mean(vals)
def graph(filename,title,subtitle,labels,values,footer):
    fig,axes=plt.subplots(1,2,figsize=(12,5.6))
    bg='#101d2e'
    fg='#ecf4ff'
    fig.patch.set_facecolor(bg)
    fig.subplots_adjust(left=.215,right=.97,top=.74,bottom=.18,wspace=.14)
    fig.text(.035,.89,title,color=fg,fontsize=18,weight='bold')
    fig.text(.035,.816,subtitle,color='#b4c6de',size=11)
    maximum=max(values(api,i,n) for api in ('opengl','vulkan') for i in range(len(labels)) for n in (0,1))
    pairs=[]
    for j,(api,ax,name) in enumerate(zip(['opengl','vulkan'],axes,['OpenGL · XWayland','Vulkan · Wayland'])):
        color=['#43dbba','#ffa56f'][j]
        ax.set_facecolor(bg)
        ax.set_title(name,loc='left',size=12,color=color,pad=10,weight='bold')
        for n in (0,1):
            v=[values(api,i,n) for i in range(len(labels))]
            bars=ax.barh([i+(-.17 if n==0 else .17) for i in range(len(labels))],v,color=color if n else '#8199bc',height=.28,zorder=3)
            ax.bar_label(bars,fmt='%.1f',padding=3,size=9,color=fg)
            pairs.append(v)
        ax.set_xlim(0,maximum*1.17)
        ax.set_ylim(len(labels)-.45,-.55)
        ax.set_yticks(range(len(labels)),labels if not j else ['']*len(labels))
        ax.tick_params(length=0,labelcolor=fg,pad=8)
        ax.spines[:].set_visible(False)
        ax.grid(axis='x',color='#2a3a50')
    fig.text(.035,.046,footer,color='#b4c6de',size=10)
    fig.savefig(root/(filename+'.png'),dpi=145)
    return '\n'.join(f'|{label}|{a:.1f} → {b:.1f}|{c:.1f} → {d:.1f}|' for label,a,b,c,d in zip(labels,*pairs))
mt=graph('inventories','Inventories and dialogs  /  Four players','Full-window FPS   •   10 seconds per phase   •   Blue-grey bars show the control',
         ['One inventory','Two inventories','Three inventories','P1 dialog only','All closed'],menu,
         'Lab.2 versus lab.3. Only menu backgrounds use the reduced cadence. The interface stays responsive to input.')
ct=graph('indoor','Enclosed views  /  Four-player tests','Four players   •   Mean FPS of two samples per condition   •   Blue-grey bars show the control',
         ['Indoor walk','Ore','Tunnel transitions','Roof opening','Underwater','Open pool','Two enclosed views'],cave,
         'Instrumented runs with the feature off and on. The playable add-on was validated separately.')
header='| Scene | OpenGL FPS | Vulkan FPS |\n|---|---:|---:|\n'
target = root / 'targeted.md'
marker = '## CPU, shadow maps and visibility'
tail = target.read_text().partition(marker)[2] if target.exists() else ''
target.write_text('''# Targeted four-camera tests

[Back to the 24-run progression](README.md). Each arrow reads control → test. Keep these workloads separate from the outdoor minute.

## Menu backgrounds

![Inventory and dialog results](inventories.png)

'''+header+mt+'''

[Per-view render counts and simulation ticks](menus.csv). Each ten-second phase ran once per configuration. Inventory screens opened for P4, P3 and P2. In both renderers, every world drew on the first frame after closing. A simulated hit restored P3 rendering for all six observed frames. The higher client rate includes reduced background work while the menu stays open. It does not describe four active players walking.

## Enclosed views · validated add-on

![Underground tests](indoor.png)

'''+header+ct+'''

[56 individual samples](caves.csv). A control surrounded each pair of experimental runs. Windows lasted 7, 5, 15, 7, 7, 6 and 6 seconds per scene after one second of settling. The mode bundles enclosure detection, filtering of solar and atmospheric effects and suppression of the shadow pass. Both builds used the same instrumented shader. The open pool skipped zero passes and the split test detected two enclosed views. Lighting and caches can change over a run. These figures cannot validate pixel accuracy. The client logged an unresolved BIOME_ICE_CAVES uniform even in regular outdoor controls. Ice cave rendering remains unverified.

Recreate both figures with `python3 scenes.py`. The [playable add-on](../../addons/enclosed-views/README.md) passed a separate manual test under Vulkan via XWayland. Automated world edits and the shader archive are excluded.
''')

if tail:
    with target.open('a') as out:
        out.write('\n' + marker + tail)
