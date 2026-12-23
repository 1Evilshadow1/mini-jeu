package com.example.mini_jeu.game;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GameControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private LeaderboardService leaderboard;

	@BeforeEach
	void clearLeaderboard() {
		leaderboard.clear();
	}

	@Test
	void gameConfigIsExposed() throws Exception {
		mockMvc.perform(get("/api/game/config"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.width").value(600))
				.andExpect(jsonPath("$.height").value(550))
				.andExpect(jsonPath("$.controls").isArray());
	}

	@Test
	void emptyLeaderboardReturnsEmptyList() throws Exception {
		mockMvc.perform(get("/api/leaderboard"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void scoreIsSavedAndRanked() throws Exception {
		mockMvc.perform(post("/api/leaderboard")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Alex\",\"score\":120}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Alex"))
				.andExpect(jsonPath("$.score").value(120))
				.andExpect(jsonPath("$.rank").value(1));

		mockMvc.perform(post("/api/leaderboard")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Bob\",\"score\":40}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.rank").value(2));

		mockMvc.perform(get("/api/leaderboard"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].name").value("Alex"));
	}

	@Test
	void scoreWithoutNameIsRejected() throws Exception {
		mockMvc.perform(post("/api/leaderboard")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"  \",\"score\":10}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void negativeScoreIsRejected() throws Exception {
		mockMvc.perform(post("/api/leaderboard")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Alex\",\"score\":-5}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void leaderboardCanBeCleared() throws Exception {
		mockMvc.perform(post("/api/leaderboard")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Alex\",\"score\":120}"))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/leaderboard")).andExpect(status().isOk());

		mockMvc.perform(get("/api/leaderboard"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}
}
