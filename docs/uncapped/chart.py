from pathlib import Path
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import csv
root=Path(__file__).parent
data=list(csv.DictReader((root/'measurements.csv').open()))
names=['Iris baseline','Scoped reloads + CPU','Progressive terrain','Weighted queues','Guest preparation','Shared meshes','Faster cache checks','Adaptive CPU budget','Staged shader setup','Shared textures','Binding reuse','RC · menus closed']
palette={'OpenGL':'#43dbba','Vulkan':'#ffa56f'}
fg='#ecf4ff'
def make(file,title,cols):
 fig,axes=plt.subplots(1,len(cols),figsize=(14,7.7))
 fig.subplots_adjust(left=.215,right=.97,top=.785,bottom=.15,wspace=.25)
 fig.patch.set_facecolor('#101d2e')
 fig.text(.028,.92,title,color=fg,fontsize=21,weight='bold')
 fig.text(.029,.865,'RX 9070 XT    /    32 chunks    /    Complementary Unbound HIGH    /    VSync off    /    Unlimited',color='#b4c6de',fontsize=12)
 for x,(key,c) in zip([.674,.84],palette.items()):
  fig.text(x,.923,('●  OpenGL  ·  X11' if key=='OpenGL' else '●  Vulkan  ·  Wayland'),color=c,weight='bold',size=11)
 for i,(ax,(field,header)) in enumerate(zip(axes,cols)):
  ax.set_facecolor('#101d2e')
  ax.set_title(header,loc='left',size=12,color=fg,pad=14,weight='bold')
  for j,(api,color) in enumerate(palette.items()):
   rows=[r for r in data if r['backend']==api and not r['run'].endswith('r')]
   vals=[float(r[field]) for r in rows]
   bars=ax.barh([int(r['stage'])+(.176 if j else -.176) for r in rows],vals,height=.29,color=color,zorder=3)
   ax.bar_label(bars,fmt='%.1f' if field!='over50' else '%.0f',padding=4,color=fg,size=8.5)
  ax.set_ylim(12.6,.38)
  ax.set_xlim(0,max(1,max(float(r[field]) for r in data))*1.21)
  ax.set_yticks(range(1,13),[f'{k+1:02d}   {s}' if not i else '' for k,s in enumerate(names)])
  ax.tick_params(axis='y',length=0,labelcolor=fg,labelsize=10,pad=10)
  ax.tick_params(axis='x',length=0,labelcolor='#b4c6de',labelsize=9)
  ax.grid(axis='x',color='#2a3a50')
  ax.spines[:].set_visible(False)
 fig.text(.029,.069,'One run per stage and backend. Same four dry routes in fresh copies of the test world. Bars show full-window performance.',color='#b4c6de',size=11)
 fig.text(.029,.033,'Join windows include profile selection. Walking starts nine seconds after route setup. The first minute includes terrain loading.',color='#b4c6de',size=10)
 fig.savefig(root/(file+'.png'),dpi=145)
 plt.close(fig)
make('joins','Joining the world  /  FPS',[(f'P{i}',f'Player {i} joins') for i in range(1,5)])
make('walk','Four players walking  /  60 s',[('walk','Mean FPS ↑'),('last30','Final 30 s  ·  FPS ↑'),('p99','P99 interval  ·  ms ↓'),('over50','Frames > 50 ms ↓')])
