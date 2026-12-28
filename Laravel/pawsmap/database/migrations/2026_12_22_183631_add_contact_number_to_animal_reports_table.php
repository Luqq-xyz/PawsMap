<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('animal_reports', function (Blueprint $table) {
            $table->string('contact_number', 30)->nullable()->after('username');
        });
    }

    public function down(): void
    {
        Schema::table('animal_reports', function (Blueprint $table) {
            $table->dropColumn('contact_number');
        });
    }
};