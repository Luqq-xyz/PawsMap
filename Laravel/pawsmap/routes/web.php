<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Admin\AnimalReportController as AdminAnimalReportController;

Route::get('/', function () {
    return redirect()->route('admin.reports.index');
});

// Coursework demonstration dashboard. Add administrator authentication before public deployment.
Route::prefix('admin')->name('admin.')->group(function () {
    Route::get('/reports', [AdminAnimalReportController::class, 'index'])->name('reports.index');
    Route::patch('/reports/{report}/status', [AdminAnimalReportController::class, 'updateStatus'])->name('reports.status');
    Route::delete('/reports/{report}', [AdminAnimalReportController::class, 'destroy'])->name('reports.destroy');
});
