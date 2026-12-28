<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class AnimalReport extends Model
{
    protected $fillable = [
        'username',
        'contact_number',
        'category',
        'status',
        'description',
        'latitude',
        'longitude',
        'location',
        'device_info',
    ];
}
