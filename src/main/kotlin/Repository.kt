package org.example

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap

class Repository(
    private val client: okhttp3.OkHttpClient
) {

    private val authorCache = ConcurrentHashMap<Long, Author>()

    private suspend fun getAuthorCached(id: Long): Author {
        return authorCache[id] ?: getAuthor(client, id).also {
            authorCache[id] = it
        }
    }

    suspend fun loadPostsWithAuthors(): List<PostWithAuthor> = coroutineScope {
        val posts = getPosts(client)

        posts.map { post ->
            async {
                val author = getAuthorCached(post.authorId)
                PostWithAuthor(post, author)
            }
        }.awaitAll()
    }
    suspend fun loadPostsWithAuthorsAndComments(): List<PostWithAuthor> = coroutineScope {
        val posts = getPosts(client)

        posts.map { post ->
            async {
                val postAuthor = getAuthorCached(post.authorId)

                val comments = getComments(client, post.id)
                val commentsWithAuthors = comments.map { comment ->
                    async {
                        val commentAuthor = getAuthorCached(comment.authorId)
                        CommentWithAuthor(comment, commentAuthor)
                    }
                }.awaitAll()

                PostWithAuthor(post, postAuthor, commentsWithAuthors)
            }
        }.awaitAll()
    }
}
