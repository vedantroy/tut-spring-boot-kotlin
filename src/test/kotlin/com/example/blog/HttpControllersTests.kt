package com.example.blog

import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.data.jdbc.core.mapping.AggregateReference
import java.util.Optional

@WebMvcTest
class HttpControllersTests(@Autowired val mockMvc: MockMvc) {

    @MockkBean
    lateinit var userRepository: UserRepository

    @MockkBean
    lateinit var articleRepository: ArticleRepository

    @Test
    fun `List articles`() {
        val johnDoe = User("johnDoe", "John", "Doe", id = 1L)
        val authorRef = AggregateReference.to<User, Long>(1L)
        val lorem5Article = Article("Lorem", "Lorem", "dolor sit amet", authorRef)
        val ipsumArticle = Article("Ipsum", "Ipsum", "dolor sit amet", authorRef)
        every { userRepository.findById(1L) } returns Optional.of(johnDoe)
        every { articleRepository.findAllByOrderByAddedAtDesc() } returns listOf(lorem5Article, ipsumArticle)
        mockMvc.perform(get("/api/article/").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("\$.[0].author.login").value(johnDoe.login))
            .andExpect(jsonPath("\$.[0].slug").value(lorem5Article.slug))
            .andExpect(jsonPath("\$.[1].author.login").value(johnDoe.login))
            .andExpect(jsonPath("\$.[1].slug").value(ipsumArticle.slug))
    }

    @Test
    fun `List users`() {
        val johnDoe = User("johnDoe", "John", "Doe")
        val janeDoe = User("janeDoe", "Jane", "Doe")
        every { userRepository.findAll() } returns listOf(johnDoe, janeDoe)
        mockMvc.perform(get("/api/user/").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("\$.[0].login").value(johnDoe.login))
            .andExpect(jsonPath("\$.[1].login").value(janeDoe.login))
    }

    @Test
    fun `Get article by slug returns article`() {
        val johnDoe = User("johnDoe", "John", "Doe", id = 1L)
        val authorRef = AggregateReference.to<User, Long>(1L)
        val article = Article("Lorem", "Lorem", "dolor sit amet", authorRef)
        every { articleRepository.findBySlug("lorem") } returns article
        every { userRepository.findById(1L) } returns Optional.of(johnDoe)
        mockMvc.perform(get("/api/article/lorem").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("\$.slug").value("lorem"))
            .andExpect(jsonPath("\$.title").value("Lorem"))
            .andExpect(jsonPath("\$.author.login").value("johnDoe"))
    }

    @Test
    fun `Get article by slug returns 404 when article not found`() {
        every { articleRepository.findBySlug("nonexistent") } returns null
        mockMvc.perform(get("/api/article/nonexistent").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `Get article by slug returns 404 when author not found`() {
        val authorRef = AggregateReference.to<User, Long>(999L)
        val article = Article("Lorem", "Lorem", "dolor sit amet", authorRef)
        every { articleRepository.findBySlug("lorem") } returns article
        every { userRepository.findById(999L) } returns Optional.empty()
        mockMvc.perform(get("/api/article/lorem").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `Get user by login returns user`() {
        val johnDoe = User("johnDoe", "John", "Doe")
        every { userRepository.findByLogin("johnDoe") } returns johnDoe
        mockMvc.perform(get("/api/user/johnDoe").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("\$.login").value("johnDoe"))
            .andExpect(jsonPath("\$.firstname").value("John"))
            .andExpect(jsonPath("\$.lastname").value("Doe"))
    }

    @Test
    fun `Get user by login returns 404 when user not found`() {
        every { userRepository.findByLogin("nonexistent") } returns null
        mockMvc.perform(get("/api/user/nonexistent").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound)
    }
}
