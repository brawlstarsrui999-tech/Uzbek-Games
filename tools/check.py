from pathlib import Path
import json
root = Path('app/src/main/assets/cefr')
seen = set()
for i, size in enumerate([800,1200,2000,2500,3000,3000],1):
    level = json.loads((root/f'level{i}.json').read_text())
    assert level['level']==i and level['words']==size
    groups = [g for t in level['topics'] for g in t['groups']]
    assert len(groups)*5==size
    for group in groups:
        assert len(group)==5
        for uz,latin,ru in group:
            assert uz and ru and latin and latin not in seen
            seen.add(latin)
levels = json.loads((root/'sentences.json').read_text())['levels']
assert len(levels)==6
sentences = [s for level in levels for t in level['topics'] for s in t['sentences']]
for uz,latin,ru,tokens,translation in sentences:
    assert ''.join(tokens)==uz.replace(' ','') and ' '.join(translation)==ru
print(len(seen),'unique entries;',len(sentences),'assembly tasks')
