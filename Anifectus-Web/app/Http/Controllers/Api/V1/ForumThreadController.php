<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\StoreForumThreadRequest;
use App\Http\Resources\ForumThreadResource;
use App\Models\ForumThread;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class ForumThreadController extends Controller
{
    public function index(Request $request): AnonymousResourceCollection
    {
        $search = $request->string('q')->trim()->toString();
        $category = $request->string('category')->trim()->toString();

        $threads = ForumThread::query()
            ->with(['author:id,name,role', 'animal:id,name'])
            ->withCount('comments')
            ->when($search !== '', function ($query) use ($search): void {
                $query->where(function ($query) use ($search): void {
                    $query->where('title', 'like', "%{$search}%")
                        ->orWhere('body', 'like', "%{$search}%");
                });
            })
            ->when($category !== '', fn ($query) => $query->where('category', $category))
            ->latest()
            ->paginate($request->integer('per_page', 15));

        return ForumThreadResource::collection($threads);
    }

    public function store(StoreForumThreadRequest $request): JsonResponse
    {
        $thread = ForumThread::create([
            ...$request->validated(),
            'user_id' => $request->user()->id,
            'category' => $request->input('category', 'umum'),
        ]);

        return response()->json([
            'data' => new ForumThreadResource($thread->load(['author:id,name,role', 'animal:id,name'])->loadCount('comments')),
        ], 201);
    }

    public function show(ForumThread $thread): ForumThreadResource
    {
        return new ForumThreadResource(
            $thread->load(['author:id,name,role', 'animal:id,name', 'comments' => fn ($query) => $query->with('author:id,name,role')->oldest()])
                ->loadCount('comments'),
        );
    }
}
