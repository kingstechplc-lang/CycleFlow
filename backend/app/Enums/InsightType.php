<?php

namespace App\Enums;

enum InsightType: string
{
    case CYCLE_REGULARITY = 'cycle_regularity';
    case SYMPTOM_PATTERN = 'symptom_pattern';
    case MOOD_TREND = 'mood_trend';
    case FERTILITY = 'fertility';
    case HEALTH_TIP = 'health_tip';
    case PREGNANCY_MILESTONE = 'pregnancy_milestone';
}
