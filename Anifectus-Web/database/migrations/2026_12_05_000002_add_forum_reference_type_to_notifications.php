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
        Schema::table('notifications', function (Blueprint $table) {
            $table->enum('reference_type', ['adoption_application', 'vaccination_proof', 'chat_message', 'user_verification', 'animal', 'forum_thread'])->change();
        });

        Schema::table('notification_deliveries', function (Blueprint $table) {
            $table->enum('reference_type', ['adoption_application', 'vaccination_proof', 'chat_message', 'user_verification', 'animal', 'forum_thread'])->nullable()->change();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('notifications', function (Blueprint $table) {
            $table->enum('reference_type', ['adoption_application', 'vaccination_proof', 'chat_message', 'user_verification', 'animal'])->change();
        });

        Schema::table('notification_deliveries', function (Blueprint $table) {
            $table->enum('reference_type', ['adoption_application', 'vaccination_proof', 'chat_message', 'user_verification', 'animal'])->nullable()->change();
        });
    }
};
