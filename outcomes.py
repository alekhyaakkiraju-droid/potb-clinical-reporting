"""WO-023 — Clinical outcome tracking."""
from dataclasses import dataclass, field
from datetime import datetime
from typing import Optional
from enum import Enum


class OutcomeType(str, Enum):
    RESPONSE = "response"
    PROGRESSION = "progression"
    ADVERSE_EVENT = "adverse_event"
    SURVIVAL = "survival"


@dataclass
class OutcomeRecord:
    case_id: str
    outcome_type: OutcomeType
    value: str
    recorded_at: datetime = field(default_factory=datetime.utcnow)
    therapy: Optional[str] = None
    notes: Optional[str] = None


_outcomes: list[OutcomeRecord] = []


def record_outcome(
    case_id: str,
    outcome_type: OutcomeType,
    value: str,
    therapy: Optional[str] = None,
    notes: Optional[str] = None,
) -> OutcomeRecord:
    record = OutcomeRecord(
        case_id=case_id,
        outcome_type=outcome_type,
        value=value,
        therapy=therapy,
        notes=notes,
    )
    _outcomes.append(record)
    return record


def get_outcomes(case_id: Optional[str] = None) -> list[OutcomeRecord]:
    if case_id:
        return [o for o in _outcomes if o.case_id == case_id]
    return list(_outcomes)


def aggregate_response_rates() -> dict:
    by_therapy: dict[str, dict] = {}
    for o in _outcomes:
        if o.outcome_type != OutcomeType.RESPONSE or not o.therapy:
            continue
        stats = by_therapy.setdefault(o.therapy, {"total": 0, "positive": 0})
        stats["total"] += 1
        if o.value.lower() in ("cr", "pr", "complete", "partial"):
            stats["positive"] += 1
    return {
        therapy: {
            "responseRate": stats["positive"] / stats["total"] if stats["total"] else 0,
            "n": stats["total"],
        }
        for therapy, stats in by_therapy.items()
    }
