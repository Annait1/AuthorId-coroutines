package org.example


import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val repository = Repository(client)
    val result = repository.loadPostsWithAuthorsAndComments() // или loadPostsWithAuthors()
    println(result.take(2))
}