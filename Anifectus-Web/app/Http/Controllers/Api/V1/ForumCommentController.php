<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\NotificationReferenceType;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\StoreForumCommentRequest;
use App\Http\Resources\ForumCommentResource;
use App\Models\ForumComment;
use App\Models\ForumThread;
use App\Notifications\AppNotification;
use Illuminate\Http\JsonResponse;

class ForumCommentController extends Controller
{
    public function store(StoreForumCommentRequest $request, ForumThread $thread): JsonResponse
    {
        $comment = ForumComment::create([
            'forum_thread_id' => $thread->id,
            'user_id' => $request->user()->id,
            'body' => $request->string('body')->toString(),
        ]);

        if ($thread->user_id !== $request->user()->id) {
            $thread->author->notify(new AppNotification(
                'Balasan baru di forum',
                "{$request->user()->name} membalas diskusi \"{$thread->title}\".",
                NotificationReferenceType::ForumThread,
                $thread->id,
            ));
        }

        return response()->json([
            'data' => new ForumCommentResource($comment->load('author:id,name,role')),
        ], 201);
    }
}
