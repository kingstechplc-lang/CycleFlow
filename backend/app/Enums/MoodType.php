<?php

namespace App\Enums;

enum MoodType: string
{
    case HAPPY = 'happy';
    case SAD = 'sad';
    case ANXIOUS = 'anxious';
    case IRRITABLE = 'irritable';
    case CALM = 'calm';
    case ENERGETIC = 'energetic';
    case TIRED = 'tired';
    case EMOTIONAL = 'emotional';
    case FOCUSED = 'focused';
    case CONFIDENT = 'confident';
}
