<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Http\Resources\NotificationResource;
use App\Models\Notification;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class NotificationController extends Controller
{
    public function index(Request $request): AnonymousResourceCollection
    {
        $query = $request->user()->appNotifications()->latest('sent_at');

        $query->when($request->boolean('unread'), fn ($query) => $query->where('is_read', false));

        return NotificationResource::collection($query->paginate(20));
    }

    public function markRead(Notification $notification): NotificationResource
    {
        $this->authorize('update', $notification);

        $notification->update(['is_read' => true]);

        return new NotificationResource($notification);
    }

    public function markAllRead(Request $request): JsonResponse
    {
        $updated = $request->user()->appNotifications()->where('is_read', false)->update(['is_read' => true]);

        return response()->json(['data' => ['updated' => $updated]]);
    }
}
