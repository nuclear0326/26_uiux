"""Read-only resource audit. Candidates require review; this tool never deletes files."""
from pathlib import Path
import argparse, hashlib, json, re

parser=argparse.ArgumentParser()
parser.add_argument('--output', type=Path)
args=parser.parse_args()
root=Path(__file__).resolve().parents[1]
assets=root/'src/assets'
sources={p.relative_to(root).as_posix():p.read_text(encoding='utf-8-sig') for p in (root/'src').rglob('*.java')}
# Paths assembled by code: keep explicit reasons rather than treating a search miss as unused.
dynamic={
 **{'audio/bgm/'+name+'.wav':'GameAudio scene name and Era mapping' for name in ['menu','present','past','future']},
 **{'puzzles/wires_'+level+'.txt':'RepairModels.Wires difficulty path' for level in ['easy','hard']},
}
entries=[];by_hash={};missing=[]
for path in sorted(assets.rglob('*')):
 if not path.is_file():continue
 rel=path.relative_to(assets).as_posix()
 refs=[name for name,text in sources.items() if path.name in text or '"'+path.stem+'"' in text]
 legal=('CREDITS' in path.name or 'LICENSE' in path.name)
 reason='license/attribution retained' if legal else dynamic.get(rel)
 entries.append(dict(path=rel,bytes=path.stat().st_size,references=refs,retained_reason=reason,review_candidate=not refs and not reason))
 by_hash.setdefault(hashlib.sha256(path.read_bytes()).hexdigest(),[]).append(rel)
for name,text in sources.items():
 for resource in re.findall(r'"(/assets/[^"\n]+\.[a-zA-Z0-9]+)"',text):
  if not (root/'src'/resource.lstrip('/')).is_file():missing.append(dict(source=name,path=resource))
report=dict(asset_count=len(entries),total_bytes=sum(e['bytes'] for e in entries),assets=entries,
 duplicate_content=[v for v in by_hash.values() if len(v)>1],missing_literal_resources=missing,
 warning='Static review aid only. Dynamic/reflection paths and external authoring tools require manual review.')
if args.output:
 args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({k:v for k,v in report.items() if k!='assets'},ensure_ascii=True,indent=2))
print('Review candidates:', [e['path'] for e in entries if e['review_candidate']])
raise SystemExit(1 if missing else 0)
