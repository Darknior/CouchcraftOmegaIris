"""Summarize one directory per timed launch. Publish aggregate CSVs only."""
import csv, math, re, sys
from pathlib import Path

labels = dict(s01='Iris baseline',s02='Scoped reloads + CPU limits',s03='Progressive terrain',s04='Weighted queues',s05='Guest preparation',s06='Shared meshes',s07='Faster cache checks',s08='Adaptive CPU budget',s09='Staged shader setup',pool='Shared textures',s10='Binding reuse',vk='Vulkan check',r10='Final repeat',r08='Adaptive repeat')
def stats(dt):
    times=sorted(dt)
    return [len(dt),round(sum(dt)/1e6,3),round(1e6*len(dt)/sum(dt),2),
            *[round(times[math.ceil(q*len(dt))-1]/1000,2) for q in [.95,.99,1]],
            sum(v>50000 for v in dt)]

def analyze(root):
    header='stage,label,phase,frames,seconds,fps,p95_ms,p99_ms,max_ms,over50'.split(',')
    with open('frames.csv','w') as f,open('routes.csv','w') as routes:
        out=csv.writer(f,lineterminator='\n')
        out.writerow(header)
        route=csv.writer(routes,lineterminator='\n')
        route.writerow('stage,p1_m,p2_m,p3_m,p4_m,gpu_pct,vram_mib'.split(','))
        for stage,label in labels.items():
            p=root/stage
            if not (p/'tvrun.tsv').is_file(): continue
            log=(p/'logs/minecraft.log').read_text(errors='replace')
            assert 'WALK_FINISH' in log and 'Profile: HIGH' in log
            assert 'ComplementaryUnbound_r5.10.1.zip' in log and 'DONE_PHASE 4 players=4' in log
            joins=re.findall(r'TIMER (\d) ([\d ]+)',log)
            assert len(joins)==4
            fps=[]
            for n,t in joins:
                row=stats(list(map(int,t.split())))
                out.writerow([stage,label,'P'+n,*row])
                fps.append(row[2])
            samples=[list(map(int,l.split())) for l in (p/'tvrun.tsv').read_text().splitlines()]
            assert 60000<=samples[-1][0]<61000
            start=int(re.search(r'WALK_BEGIN (\d+)',log)[1])
            hw=[list(map(int,l.split())) for l in (p/'metrics').read_text().splitlines()]
            hw=[r for r in hw if start<=r[0]<start+60000]
            assert len(hw)>150
            dist=[v/100 for v in samples[-1][3:26:6]]
            route.writerow([stage,*dist,round(sum(r[2] for r in hw)/len(hw),1),round(sum(r[1] for r in hw)/len(hw)/2**20)])
            for name,subset in [('walk',samples),('settled',[s for s in samples if s[0]>30000])]:
                row=stats([s[1] for s in subset])
                out.writerow([stage,label,name,*row])
                fps.append(row[2])
            print(stage,*fps, min(dist))
if __name__=='__main__':analyze(Path(sys.argv[1]))
