<?php

namespace App\Enums;

enum SymptomType: string
{
    case CRAMP = 'cramp';
    case HEADACHE = 'headache';
    case BLOATING = 'bloating';
    case FATIGUE = 'fatigue';
    case NAUSEA = 'nausea';
    case BACK_PAIN = 'back_pain';
    case BREAST_TENDERNESS = 'breast_tenderness';
    case ACNE = 'acne';
    case INSOMNIA = 'insomnia';
    case CRAVING = 'craving';
    case DIZZINESS = 'dizziness';
    case SPOTTING = 'spotting';
    case OTHER = 'other';
}
