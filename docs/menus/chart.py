"""Approximate FPS from equal ten-second menu phases."""
import csv
import matplotlib.pyplot as plt

with open('menu.csv') as source:
    phases = {(row['run'], int(row['phase'])): int(row['frames']) / 10
              for row in csv.DictReader(source)}

fig, ax = plt.subplots(figsize=(10, 4))
fig.subplots_adjust(top=.74, bottom=.18, left=.08, right=.97)
fig.text(.04,.89,'How many players have an inventory open?', size=17, weight='bold')
fig.text(.04,.80,'Four cameras   /   OpenGL   /   120 FPS cap   /   Approximate full-window FPS over 10 seconds')
for run, label, offset, color in [('reference','Before',-.18,'#416197'),('final','Menu scheduling',.18,'#14846c')]:
    bars = ax.bar([i+offset for i in range(5)], [phases[run,p] for p in (1,2,3,4,5)],
                  width=.34, label=label, color=color)
    ax.bar_label(bars, fmt='%.1f', padding=3)
ax.set_xticks(range(5), ['One', 'Two', 'Three', 'P1 dialog only', 'All closed'])
ax.spines[['top','right']].set_visible(False)
ax.set_ylim(0,135)
ax.legend(ncol=2, frameon=False, loc='upper left', bbox_to_anchor=(0,-.12))
fig.savefig('menus.png', dpi=155)
