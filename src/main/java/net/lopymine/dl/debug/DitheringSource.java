package net.lopymine.dl.debug;

import java.lang.StackWalker.StackFrame;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

public record DitheringSource(@Nullable String owner, String location) {

	private static final StackWalker WALKER = StackWalker.getInstance();
	private static final Pattern MIXIN_HANDLER = Pattern.compile("^[A-Za-z]+\\$[a-z0-9]+\\$([a-z0-9_.-]+)\\$(.+)$");
	private static final String LIB_PACKAGE = "net.lopymine.dl.";
	private static final List<String> GAME_PACKAGES = List.of("net.minecraft.", "com.mojang.", "java.", "jdk.", "sun.", "org.spongepowered.", "com.llamalad7.");
	private static final int OWNER_SEARCH_DEPTH = 16;
	private static final int LOCATION_DEPTH = 3;

	public static DitheringSource capture() {
		List<StackFrame> frames = WALKER.walk((stream) -> stream
				.filter((frame) -> !frame.getClassName().startsWith(LIB_PACKAGE))
				.limit(OWNER_SEARCH_DEPTH)
				.toList());
		String location = frames.stream()
				.limit(LOCATION_DEPTH)
				.map(DitheringSource::getFrameName)
				.collect(Collectors.joining(" <- "));
		return new DitheringSource(findOwner(frames), location.isEmpty() ? "unknown" : location);
	}

	@Nullable
	private static String findOwner(List<StackFrame> frames) {
		for (StackFrame frame : frames) {
			Matcher matcher = MIXIN_HANDLER.matcher(frame.getMethodName());
			if (matcher.matches()) {
				return matcher.group(1);
			}
		}
		for (StackFrame frame : frames) {
			String className = frame.getClassName();
			if (GAME_PACKAGES.stream().noneMatch(className::startsWith)) {
				int index = className.lastIndexOf('.');
				return index == -1 ? className : className.substring(0, index);
			}
		}
		return null;
	}

	private static String getFrameName(StackFrame frame) {
		String className = frame.getClassName();
		return className.substring(className.lastIndexOf('.') + 1) + "." + frame.getMethodName();
	}

	public boolean isSameOwner(@Nullable DitheringSource other) {
		return other == null || this.owner == null || other.owner == null || this.owner.equals(other.owner);
	}

	public String getOwnerName() {
		return this.owner == null ? "unknown" : this.owner;
	}

	@Override
	public String toString() {
		return this.getOwnerName() + " -> " + this.location;
	}
}
