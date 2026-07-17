<?php

namespace App\Enums;

enum AppMode: string
{
    case TRACKING = 'tracking';
    case PREGNANCY = 'pregnancy';
    case TRYING_TO_CONCEIVE = 'trying_to_conceive';
}
