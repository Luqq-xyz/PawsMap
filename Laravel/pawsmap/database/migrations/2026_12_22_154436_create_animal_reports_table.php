<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
{
    Schema::create('animal_reports', function (Blueprint $table) {
        $table->id();

        $table->string('username');
        $table->string('category');

        $table->text('description');

        $table->decimal('latitude', 10, 7);
        $table->decimal('longitude', 10, 7);

        $table->string('location')->nullable();

        $table->string('device_info')->nullable();

        $table->timestamps();
    });
}

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('animal_reports');
    }
};
