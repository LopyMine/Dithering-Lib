package net.lopymine.dl.debug;

import java.util.*;
import lombok.Getter;
import net.lopymine.mossylib.logger.MossyLogger;

public class DitheringTrace {

	private static final int MAX_LINES = 4096;

	private final List<String> lines = new ArrayList<>();
	@Getter
	private int submits;
	@Getter
	private int draws;
	private int skipped;

	public void add(String format, Object... args) {
		if (this.lines.size() >= MAX_LINES) {
			this.skipped++;
			return;
		}
		this.lines.add(format.formatted(args));
	}

	public void addSubmit(String format, Object... args) {
		this.submits++;
		this.add(format, args);
	}

	public void addDraw(String format, Object... args) {
		this.draws++;
		this.add(format, args);
	}

	public void print(MossyLogger logger) {
		StringBuilder builder = new StringBuilder("---- dithering frame trace: %d submits, %d draws ----".formatted(this.submits, this.draws));
		for (String line : this.lines) {
			builder.append("\n  ").append(line);
		}
		if (this.skipped > 0) {
			builder.append("\n  ... %d more lines skipped".formatted(this.skipped));
		}
		builder.append("\n---- end of dithering frame trace ----");
		logger.info(builder.toString());
	}
}
