from __future__ import annotations

import io
import re
from dataclasses import dataclass
from typing import Iterable

from pdfminer.high_level import extract_text

from app.courses import ANDROID_COURSE, DS_COURSE, IOS_COURSE, UIUX_COURSE, WEB_COURSE


FIELD_RULES = [
    {
        "field": "Data Science",
        "keywords": {"tensorflow", "keras", "pytorch", "machine learning", "deep learning", "flask", "streamlit", "pandas", "numpy"},
        "recommended": ["Data Visualization", "Predictive Analysis", "Statistical Modeling", "Data Mining", "ML Algorithms", "Scikit-learn", "Tensorflow", "Flask", "Streamlit"],
        "courses": DS_COURSE,
    },
    {
        "field": "Web Development",
        "keywords": {"react", "django", "node js", "react js", "php", "laravel", "javascript", "angular js", "asp.net", "flask", "html", "css"},
        "recommended": ["React", "Django", "Node JS", "TypeScript", "REST API", "SQL", "Testing", "Docker"],
        "courses": WEB_COURSE,
    },
    {
        "field": "Android Development",
        "keywords": {"android", "android development", "flutter", "kotlin", "xml", "kivy"},
        "recommended": ["Android", "Kotlin", "Flutter", "Java", "SQLite", "Git", "Material Design"],
        "courses": ANDROID_COURSE,
    },
    {
        "field": "IOS Development",
        "keywords": {"ios", "ios development", "swift", "cocoa", "cocoa touch", "xcode"},
        "recommended": ["iOS", "Swift", "Xcode", "Objective-C", "SQLite", "Auto Layout", "UIKit"],
        "courses": IOS_COURSE,
    },
    {
        "field": "UI-UX Development",
        "keywords": {"ux", "adobe xd", "figma", "ui", "prototyping", "wireframes", "photoshop", "illustrator", "user research", "user experience"},
        "recommended": ["UI", "User Experience", "Figma", "Prototyping", "Wireframes", "User Research", "Design Systems"],
        "courses": UIUX_COURSE,
    },
]

KNOWN_SKILLS = sorted({keyword for rule in FIELD_RULES for keyword in rule["keywords"]} | {
    "python", "java", "spring", "spring boot", "mysql", "postgresql", "sql", "mongodb", "docker",
    "git", "linux", "aws", "azure", "typescript", "html", "css", "bootstrap", "tailwind",
    "communication", "leadership", "excel", "power bi",
})

SCORE_SECTIONS = [
    (("objective", "summary", "profile"), 6),
    (("education", "school", "college", "university"), 12),
    (("experience", "work experience", "employment"), 16),
    (("internship", "internships"), 6),
    (("skills", "technical skills"), 7),
    (("hobbies",), 4),
    (("interests",), 5),
    (("achievements", "awards"), 13),
    (("certifications", "certification", "licenses"), 12),
    (("projects", "project"), 19),
]


@dataclass(frozen=True)
class Course:
    name: str
    url: str


def analyze_pdf(pdf_bytes: bytes, filename: str) -> dict:
    text = extract_text(io.BytesIO(pdf_bytes)) or ""
    if not text.strip():
        raise ValueError("Could not extract text from this PDF.")

    skills = extract_skills(text)
    predicted_field, recommended_skills, courses = recommend(skills)
    score, score_breakdown = score_resume(text)

    return {
        "fileName": filename,
        "name": extract_name(text),
        "email": extract_email(text),
        "mobileNumber": extract_phone(text),
        "degree": extract_degree(text),
        "skills": skills,
        "noOfPages": estimate_pages(pdf_bytes),
        "candidateLevel": candidate_level(text, estimate_pages(pdf_bytes)),
        "predictedField": predicted_field,
        "recommendedSkills": recommended_skills,
        "recommendedCourses": [{"name": name, "url": url} for name, url in courses[:5]],
        "resumeScore": score,
        "scoreBreakdown": score_breakdown,
    }


def normalize(text: str) -> str:
    return re.sub(r"\s+", " ", text).strip()


def extract_email(text: str) -> str | None:
    match = re.search(r"[\w.+-]+@[\w-]+\.[\w.-]+", text)
    return match.group(0) if match else None


def extract_phone(text: str) -> str | None:
    match = re.search(r"(?:\+?\d{1,3}[-.\s]?)?(?:\(?\d{2,4}\)?[-.\s]?)?\d{3,4}[-.\s]?\d{4}", text)
    return match.group(0).strip() if match else None


def extract_name(text: str) -> str | None:
    for line in text.splitlines():
        candidate = line.strip()
        if 2 <= len(candidate.split()) <= 4 and not extract_email(candidate) and not re.search(r"\d", candidate):
            return candidate.title()
    return None


def extract_degree(text: str) -> list[str]:
    degree_patterns = ["bachelor", "master", "b.sc", "m.sc", "b.tech", "m.tech", "b.e", "m.e", "phd", "mba", "bca", "mca"]
    lower = text.lower()
    return [degree for degree in degree_patterns if degree in lower]


def extract_skills(text: str) -> list[str]:
    lower = normalize(text.lower())
    found = [skill for skill in KNOWN_SKILLS if re.search(rf"\b{re.escape(skill)}\b", lower)]
    return sorted({skill.title() for skill in found})


def recommend(skills: Iterable[str]) -> tuple[str, list[str], list[tuple[str, str]]]:
    lower_skills = {skill.lower() for skill in skills}
    for rule in FIELD_RULES:
        if lower_skills & rule["keywords"]:
            return rule["field"], list(rule["recommended"]), list(rule["courses"])
    return "NA", ["No Recommendations"], []


def candidate_level(text: str, pages: int) -> str:
    lower = text.lower()
    if pages < 1:
        return "NA"
    if "work experience" in lower or "experience" in lower:
        return "Experienced"
    if "internship" in lower or "internships" in lower:
        return "Intermediate"
    return "Fresher"


def score_resume(text: str) -> tuple[int, list[dict]]:
    lower = text.lower()
    total = 0
    breakdown = []
    for keywords, points in SCORE_SECTIONS:
        matched = any(keyword in lower for keyword in keywords)
        if matched:
            total += points
        breakdown.append({"section": keywords[0].title(), "matched": matched, "points": points if matched else 0})
    return min(total, 100), breakdown


def estimate_pages(pdf_bytes: bytes) -> int:
    return max(1, pdf_bytes.count(b"/Type /Page"))

