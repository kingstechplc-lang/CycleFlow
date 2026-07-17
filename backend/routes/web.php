<?php

use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return ['app' => 'CycleFlow API', 'version' => '1.0'];
});
