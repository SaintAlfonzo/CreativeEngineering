// SPDX-License-Identifier: GPL-3.0-only
// Does this computer's memory keep what is written to it? For JVM crashes with a damaged heap (performance-and-server #66).
//
//     gcc -O2 -o OUT tools/perf/ram_pattern_test.c && OUT GIGABYTES SECONDS
//
// Fills the memory with a pattern, waits, reads it back, and prints every word that changed with the bits that differ
// (one bit = typical of a bad memory cell). No root needed. It sees only the pages it is given, so no error found does
// not prove the memory good; an error found proves it bad. Exit 1 on an error.
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <time.h>
#include <unistd.h>

static uint64_t word(int pass, size_t i) {
	switch (pass % 6) {
	case 0: return 0;
	case 1: return ~0ULL;
	case 2: return 0x5555555555555555ULL;
	case 3: return 0xAAAAAAAAAAAAAAAAULL;
	default: {  // a different value per word and pass
		uint64_t x = (i + 1) * 0x9E3779B97F4A7C15ULL + (uint64_t) pass;
		x ^= x >> 31;
		return x * 0xBF58476D1CE4E5B9ULL;
	}
	}
}

int main(int argc, char **argv) {
	if (argc < 3) return 2;
	size_t n = (size_t) (atof(argv[1]) * (1 << 27));
	time_t end = time(NULL) + atoi(argv[2]);
	uint64_t *m = malloc(n * 8);
	if (!m) return 2;
	long bad = 0;
	int pass = 0;
	do {
		for (size_t i = 0; i < n; i++) m[i] = word(pass, i);
		sleep(2);
		for (size_t i = 0; i < n; i++) {
			uint64_t want = word(pass, i), got = ((volatile uint64_t *) m)[i];
			if (got != want && bad++ < 40)
				printf("BAD pass %d word %zu wrote %016lx read %016lx bits %016lx\n", pass, i, want, got, want ^ got);
		}
		printf("pass %d done, %ld bad words\n", pass, bad);
		fflush(stdout);
		pass++;
	} while (time(NULL) < end);
	return bad ? 1 : 0;
}
