<?php

namespace App\Enums;

enum NotificationType: string
{
    case STREAK = 'streak';
    case BADGE = 'badge';
    case LEVEL_UP = 'level_up';
    case PREDICTION = 'prediction';
    case REMINDER = 'reminder';
    case TIP = 'tip';
    case ACHIEVEMENT = 'achievement';
    case SYSTEM = 'system';
}
