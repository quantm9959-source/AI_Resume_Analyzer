from app.analyzer import candidate_level, recommend, score_resume


def test_score_resume_counts_each_section_only_when_present():
    score, breakdown = score_resume("Summary Education Skills Projects")
    assert score == 44
    assert [item["matched"] for item in breakdown if item["section"] in {"Objective", "Education", "Skills", "Projects"}]


def test_recommend_web_development_from_react_skill():
    field, skills, courses = recommend(["React", "SQL"])
    assert field == "Web Development"
    assert "TypeScript" in skills
    assert courses


def test_candidate_level_prefers_experience():
    assert candidate_level("Work Experience Internship", 2) == "Experienced"

