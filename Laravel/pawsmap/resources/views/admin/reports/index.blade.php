<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PawsMap | Admin Dashboard</title>
    <style>
        *{box-sizing:border-box}body{margin:0;background:#f4f7f6;color:#24332f;font-family:Arial,sans-serif}.nav{background:#164e43;color:#fff;padding:19px 5%;display:flex;justify-content:space-between;align-items:center}.nav strong{font-size:23px}.nav span{color:#d6e8e1;font-size:13px}.wrap{max-width:1500px;margin:32px auto;padding:0 22px}.heading{margin-bottom:22px}.heading h1{margin:0 0 7px;font-size:28px}.muted{color:#718078}.stats{display:grid;grid-template-columns:repeat(4,1fr);gap:14px;margin:22px 0}.stat{background:#fff;border:1px solid #e2e9e5;border-radius:12px;padding:19px}.stat small{color:#718078}.stat b{display:block;font-size:29px;margin-top:9px}.total{border-left:5px solid #164e43}.help{border-left:5px solid #dc5353}.feed{border-left:5px solid #e6ad36}.adopt{border-left:5px solid #36a875}.status-stats{display:flex;gap:9px;flex-wrap:wrap;margin:0 0 22px}.pill{background:#fff;border:1px solid #e1e8e4;border-radius:30px;padding:9px 13px;font-size:13px}.panel{background:#fff;border:1px solid #e2e9e5;border-radius:12px;padding:22px}.flash{padding:12px 15px;border-radius:8px;margin-bottom:16px;background:#e0f2e9;color:#166344}.filters{display:flex;gap:9px;flex-wrap:wrap;margin:16px 0}.filters input,.filters select{padding:10px;border:1px solid #d6dfda;border-radius:7px;background:white}.btn{display:inline-block;border:0;border-radius:7px;padding:10px 13px;background:#164e43;color:#fff;text-decoration:none;cursor:pointer}.btn-danger{background:#b83232}.btn-light{background:#edf3f0;color:#24443a}.table-wrap{overflow-x:auto}table{width:100%;border-collapse:collapse;min-width:1150px}th{text-align:left;background:#f2f6f4;color:#63736b;font-size:11px;text-transform:uppercase;padding:13px}td{padding:13px;border-bottom:1px solid #edf1ee;font-size:13px;vertical-align:top} .tag{display:inline-block;padding:6px 9px;border-radius:20px;font-size:11px;font-weight:bold;white-space:nowrap}.needs{background:#fee2e2;color:#a51d1d}.feeding{background:#fef3c7;color:#895b08}.adoption{background:#d1fae5;color:#065f46}.pending{background:#fff1cc;color:#8a5a00}.progress{background:#dbeafe;color:#1e40af}.resolved{background:#dcfce7;color:#166534}.desc{max-width:220px;line-height:1.5}.actions{display:flex;gap:7px;align-items:center}.actions select{padding:8px;border:1px solid #d6dfda;border-radius:6px}.pagination{margin-top:20px}.pagination nav{display:flex;justify-content:space-between}.pagination a,.pagination span{padding:7px 10px;text-decoration:none;color:#164e43}@media(max-width:850px){.stats{grid-template-columns:repeat(2,1fr)}}@media(max-width:520px){.stats{grid-template-columns:1fr}.nav{align-items:flex-start;gap:7px;flex-direction:column}.wrap{padding:0 12px}.panel{padding:13px}}
    </style>
</head>
<body>
<header class="nav"><strong>🐾 PawsMap</strong><span>Administrator Dashboard</span></header>
<main class="wrap">
    <section class="heading"><h1>Dashboard Overview</h1><div class="muted">Monitor and manage community stray animal reports.</div></section>
    @if(session('success'))<div class="flash">{{ session('success') }}</div>@endif
    @if($errors->any())<div class="flash" style="background:#fee2e2;color:#991b1b">{{ $errors->first() }}</div>@endif
    <section class="stats">
        <div class="stat total"><small>Total Reports</small><b>{{ $totalReports }}</b></div>
        <div class="stat help"><small>Needs Help</small><b>{{ $needsHelp }}</b></div>
        <div class="stat feed"><small>Feeding Spots</small><b>{{ $feedingSpots }}</b></div>
        <div class="stat adopt"><small>Up for Adoption</small><b>{{ $adoptions }}</b></div>
    </section>
    <div class="status-stats"><span class="pill">🟡 Pending: <b>{{ $pendingReports }}</b></span><span class="pill">🔵 In Progress: <b>{{ $inProgressReports }}</b></span><span class="pill">🟢 Resolved: <b>{{ $resolvedReports }}</b></span></div>
    <section class="panel">
        <h2 style="margin:0">Animal Reports</h2><p class="muted" style="font-size:13px">Search, filter, update report status or remove a report.</p>
        <form method="GET" action="{{ route('admin.reports.index') }}" class="filters">
            <input type="text" name="search" placeholder="Search username, description, location..." value="{{ request('search') }}">
            <select name="category"><option value="">All categories</option>@foreach(['Needs Help','Feeding Spot','Up for Adoption'] as $category)<option value="{{ $category }}" @selected(request('category')===$category)>{{ $category }}</option>@endforeach</select>
            <select name="status"><option value="">All statuses</option>@foreach(['Pending','In Progress','Resolved'] as $status)<option value="{{ $status }}" @selected(request('status')===$status)>{{ $status }}</option>@endforeach</select>
            <button class="btn" type="submit">Apply filters</button><a class="btn btn-light" href="{{ route('admin.reports.index') }}">Reset</a>
        </form>
        <div class="table-wrap"><table>
            <thead><tr><th>ID</th><th>Reporter</th><th>Contact</th><th>Date & Time</th><th>Category</th><th>Description</th><th>Location</th><th>Coordinates</th><th>Device Information</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
            @forelse($reports as $report)
                <tr>
                    <td>#{{ $report->id }}</td><td>{{ $report->username }}</td><td>{{ $report->contact_number ?: '—' }}</td>
                    <td>{{ $report->created_at?->format('d M Y, h:i A') }}</td>
                    <td><span class="tag {{ $report->category==='Needs Help'?'needs':($report->category==='Feeding Spot'?'feeding':'adoption') }}">{{ $report->category }}</span></td>
                    <td class="desc">{{ $report->description }}</td><td>{{ $report->location ?: 'Not provided' }}</td>
                    <td>{{ $report->latitude }}, {{ $report->longitude }}</td><td class="desc">{{ $report->device_info ?: 'Not provided' }}</td>
                    <td><span class="tag {{ $report->status==='Resolved'?'resolved':($report->status==='In Progress'?'progress':'pending') }}">{{ $report->status ?: 'Pending' }}</span></td>
                    <td><div class="actions">
                        <form method="POST" action="{{ route('admin.reports.status',$report) }}">@csrf @method('PATCH')
                            <select name="status" aria-label="Report status" onchange="this.form.submit()">
                                @foreach(['Pending','In Progress','Resolved'] as $status)<option value="{{ $status }}" @selected(($report->status ?: 'Pending')===$status)>{{ $status }}</option>@endforeach
                            </select>
                        </form>
                        <form method="POST" action="{{ route('admin.reports.destroy',$report) }}" onsubmit="return confirm('Delete report #{{ $report->id }}? This cannot be undone.')">@csrf @method('DELETE')<button class="btn btn-danger" type="submit">Delete</button></form>
                    </div></td>
                </tr>
            @empty<tr><td colspan="11" style="text-align:center;padding:35px;color:#718078">No reports match your filters.</td></tr>@endforelse
            </tbody>
        </table></div>
        <div class="pagination">{{ $reports->links() }}</div>
    </section>
    <p class="muted" style="font-size:12px;margin:16px 2px">PawsMap · Community Animal Reporting System</p>
</main>
</body></html>
