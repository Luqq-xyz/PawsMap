<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AnimalReport;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;

class AnimalReportController extends Controller
{
    public function index()
    {
        return response()->json([
            'success' => true,
            'data' => AnimalReport::latest()->get(),
        ]);
    }

    public function store(Request $request)
    {
        $validated = $request->validate([
            'username' => ['required', 'string', 'max:255'],
            'contact_number' => ['required_if:category,Up for Adoption', 'nullable', 'string', 'max:30'],
            'category' => ['required', Rule::in(['Needs Help', 'Feeding Spot', 'Up for Adoption'])],
            'description' => ['required', 'string', 'max:2000'],
            'latitude' => ['required', 'numeric', 'between:-90,90'],
            'longitude' => ['required', 'numeric', 'between:-180,180'],
            'location' => ['nullable', 'string', 'max:255'],
            'device_info' => ['nullable', 'string', 'max:1000'],
        ]);

        $validated['device_info'] = $validated['device_info'] ?? $request->userAgent();
        $validated['status'] = 'Pending';

        $report = AnimalReport::create($validated);

        return response()->json([
            'success' => true,
            'message' => 'Animal report submitted successfully!',
            'data' => $report,
        ], 201);
    }
}
