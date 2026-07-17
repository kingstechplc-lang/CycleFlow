<?php

namespace App\Enums;

enum FlowLevel: string
{
    case NONE = 'none';
    case LIGHT = 'light';
    case MEDIUM = 'medium';
    case HEAVY = 'heavy';
    case VERY_HEAVY = 'very_heavy';
}
