# -*- coding: utf-8 -*-
"""Génère app/src/main/assets/fr_content.json à partir des données par niveau."""
import importlib
import json
import sys

LEVELS = [
    ("content.a1_1", "A1.1", "Niveau 1 · A1.1",
     "Grand débutant : premiers mots, se présenter, vocabulaire de base."),
    ("content.a1", "A1", "Niveau 2 · A1",
     "Débutant : vie quotidienne, verbes essentiels, présent simple."),
    ("content.b1", "B1", "Niveau 3 · B1",
     "Intermédiaire : temps du passé, opinions, société et médias."),
    ("content.b2", "B2", "Niveau 4 · B2",
     "Avancé : subjonctif, argumentation, expressions idiomatiques."),
    ("content.c1", "C1", "Niveau 5 · C1",
     "Autonome : nuances, registres, vocabulaire abstrait et professionnel."),
    ("content.c2", "C2", "Niveau 6 · C2",
     "Maîtrise : figures de style, culture littéraire, finesse lexicale."),
]


def normalize_sentence(s):
    """Accepte (avant, après, réponse, distracteurs, explication)
    ou (avant, réponse, distracteurs, explication)."""
    s = [x.strip() if isinstance(x, str) else x for x in s]
    if len(s) == 5:
        before, after, answer, distractors, expl = s
    elif len(s) == 4 and isinstance(s[2], list):
        before, answer, distractors, expl = s
        after = ""
    else:
        raise ValueError("Format de phrase inattendu : %r" % (s,))
    distractors = []
    for d in s[3] if len(s) == 5 else s[2]:
        d = d.strip()
        if d and d != answer and d not in distractors:
            distractors.append(d)
    return [before, after, answer, distractors, expl]


def validate(title, vocab, sentences, questions, level_id, step_index):
    problems = []
    if len(vocab) != 6:
        problems.append("vocab: %d (attendu 6)" % len(vocab))
    words = [v[0] for v in vocab]
    if len(set(words)) != len(words):
        problems.append("vocab en double")
    for w, d in vocab:
        if not w or not d:
            problems.append("vocab vide")
    for before, after, answer, distractors, expl in sentences:
        if not before and not after:
            problems.append("phrase sans contexte")
        if len(distractors) < 2:
            problems.append("moins de 2 distracteurs : " + answer)
        if answer in distractors:
            problems.append("réponse parmi les distracteurs : " + answer)
    for prompt, options, idx, expl in questions:
        if idx < 0 or idx >= len(options):
            problems.append("answerIndex invalide : " + prompt)
        if len(set(o.strip() for o in options)) != len(options):
            problems.append("options en double : %s" % prompt)
    if problems:
        print("[%s étape] %s" % (level_id, title))
        for p in problems:
            print("   - " + p)
    return problems


def main():
    levels = []
    total_problems = 0
    total_steps = 0
    for module, level_id, name, description in LEVELS:
        data = importlib.import_module(module)
        steps = []
        for step_index, step in enumerate(data.STEPS):
            title, vocab, sentences, questions = step
            vocab = [[w.strip(), d.strip()] for w, d in vocab]
            sentences = [normalize_sentence(s) for s in sentences]
            questions = [[q[0].strip(), [o.strip() for o in q[1]], q[2], q[3].strip()]
                         for q in questions]
            total_problems += len(validate(title, vocab, sentences, questions, level_id, step_index))
            steps.append({
                "title": title,
                "vocab": vocab,
                "sentences": sentences,
                "questions": questions,
            })
            total_steps += 1
        levels.append({"id": level_id, "name": name, "description": description, "steps": steps})

    if total_problems:
        print("\n%d problème(s) détecté(s)." % total_problems)
        sys.exit(1)

    out = json.dumps({"levels": levels}, ensure_ascii=False, indent=1)
    path = "../app/src/main/assets/fr_content.json"
    with open(path, "w", encoding="utf-8") as f:
        f.write(out)
    n_vocab = sum(len(s["vocab"]) for lv in levels for s in lv["steps"])
    print("OK : %d niveaux, %d étapes, %d mots de vocabulaire -> %s (%.1f Ko)"
          % (len(levels), total_steps, n_vocab, path, len(out.encode("utf-8")) / 1024))


if __name__ == "__main__":
    main()
