import json, joblib
from pathlib import Path
m = joblib.load('ml/modele/spam_model.joblib')
metrics = json.loads(Path('ml/modele/metrics.json').read_text(encoding='utf-8'))
vec = m.named_steps['tfidf']
clf = m.named_steps['clf']
out = {
  'classes': clf.classes_.tolist(),
  'vocab': {k:int(v) for k,v in vec.vocabulary_.items()},
  'idf': [round(float(x),6) for x in vec.idf_],
  'class_log_prior': [round(float(x),8) for x in clf.class_log_prior_],
  'feature_log_prob': [[round(float(x),6) for x in row] for row in clf.feature_log_prob_],
  'ngram_range': list(vec.ngram_range),
  'min_df': int(vec.min_df),
  'token_pattern': vec.token_pattern,
  'metrics': metrics,
}
p = Path('android/app/src/main/assets/model.json')
p.write_text(json.dumps(out, ensure_ascii=False, separators=(',',':')), encoding='utf-8')
print('bytes=', p.stat().st_size)
