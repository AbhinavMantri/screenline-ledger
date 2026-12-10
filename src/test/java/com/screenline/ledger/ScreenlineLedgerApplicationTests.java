package com.screenline.ledger;

import com.screenline.ledger.repository.WatchlistRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ScreenlineLedgerApplicationTests {

	@Autowired
	private WatchlistRepository watchlistRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void loadsTenSyntheticWatchlistEntriesAtStartup() {
		assertEquals(10, watchlistRepository.entries().size());
	}

}
