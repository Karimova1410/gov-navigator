from app.lang import detect_language
from app.model import Classifier


def test_detect_kyrgyz():
    assert detect_language("Балам төрөлдү кандай документтер керек") == "ky"


def test_detect_russian():
    assert detect_language("У меня родился ребенок, какие документы нужны?") == "ru"


def test_detect_mixed():
    assert detect_language("Балам төрөлдү какие документы нужны") == "mixed"


def test_classifier_known_situation():
    clf = Classifier.load()
    r = clf.predict("ребенок туулду эмне кылыш керек")
    assert r["label"] == "birth_of_child"
    assert len(r["top"]) == 3


def test_classifier_out_of_scope():
    clf = Classifier.load()
    r = clf.predict("какая погода завтра в Бишкеке")
    assert r["out_of_scope"] is True
