<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\StoreDeviceTokenRequest;
use App\Models\DeviceToken;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class DeviceTokenController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        return response()->json([
            'data' => $request->user()->deviceTokens()->get()->map(fn (DeviceToken $token): array => [
                'id' => $token->id,
                'platform' => $token->platform,
                'created_at' => $token->created_at,
            ]),
        ]);
    }

    public function store(StoreDeviceTokenRequest $request): JsonResponse
    {
        $token = DeviceToken::updateOrCreate(
            ['token' => $request->string('token')->toString()],
            [
                'user_id' => $request->user()->id,
                'platform' => $request->string('platform')->toString(),
            ],
        );

        return response()->json([
            'data' => [
                'id' => $token->id,
                'platform' => $token->platform,
            ],
        ], 201);
    }

    public function destroy(DeviceToken $deviceToken): JsonResponse
    {
        $this->authorize('delete', $deviceToken);

        $deviceToken->delete();

        return response()->json(null, 204);
    }
}
