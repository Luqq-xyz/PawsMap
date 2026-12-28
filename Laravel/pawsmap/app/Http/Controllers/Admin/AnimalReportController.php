<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\AnimalReport;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\View\View;

class AnimalReportController extends Controller
{
    public function index(Request $request): View
    {
        $query = AnimalReport::query();

        if ($request->filled('category')) {
            $query->where('category', $request->string('category')->toString());
        }

        if ($request->filled('status')) {
            $query->where('status', $request->string('status')->toString());
        }

        if ($request->filled('search')) {
            $search = $request->string('search')->toString();
            $query->where(function ($builder) use ($search) {
                $builder->where('username', 'like', "%{$search}%")
                    ->orWhere('description', 'like', "%{$search}%")
                    ->orWhere('location', 'like', "%{$search}%")
                    ->orWhere('contact_number', 'like', "%{$search}%");
            });
        }

        $reports = $query->latest()->paginate(10)->withQueryString();

        return view('admin.reports.index', [
            'reports' => $reports,
            'totalReports' => AnimalReport::count(),
            'needsHelp' => AnimalReport::where('category', 'Needs Help')->count(),
            'feedingSpots' => AnimalReport::where('category', 'Feeding Spot')->count(),
            'adoptions' => AnimalReport::where('category', 'Up for Adoption')->count(),
            'pendingReports' => AnimalReport::where('status', 'Pending')->count(),
            'inProgressReports' => AnimalReport::where('status', 'In Progress')->count(),
            'resolvedReports' => AnimalReport::where('status', 'Resolved')->count(),
        ]);
    }

    public function updateStatus(Request $request, AnimalReport $report): RedirectResponse
    {
        $validated = $request->validate([
            'status' => ['required', 'in:Pending,In Progress,Resolved'],
        ]);

        $report->update($validated);

        return back()->with('success', "Report #{$report->id} status updated.");
    }

    public function destroy(AnimalReport $report): RedirectResponse
    {
        $id = $report->id;
        $report->delete();

        return back()->with('success', "Report #{$id} deleted successfully.");
    }
}
