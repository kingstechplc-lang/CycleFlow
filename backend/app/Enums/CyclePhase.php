<?php

namespace App\Enums;

enum CyclePhase: string
{
    case MENSTRUAL = 'menstrual';
    case FOLLICULAR = 'follicular';
    case OVULATORY = 'ovulatory';
    case LUTEAL = 'luteal';
}
