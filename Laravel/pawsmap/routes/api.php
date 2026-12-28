<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\AnimalReportController;

Route::get('/reports', [AnimalReportController::class, 'index']);

Route::post('/reports', [AnimalReportController::class, 'store']);