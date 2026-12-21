/*
 * This file is part of Brewday.
 *
 * Brewday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Brewday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Brewday.  If not, see https://www.gnu.org/licenses.
 */

package mclachlan.brewday.testsupport;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

/**
 * Runs every compiled JUnit class whose name ends in {@code Test}.
 */
public class AllJUnitTests
{
	public static void main(String[] args) throws Exception
	{
		Path root = Path.of(args.length > 0 ? args[0] : "build/test-classes");
		List<Class<?>> classes = new ArrayList<>();
		try (Stream<Path> walk = Files.walk(root))
		{
			List<Path> files = walk
				.filter(Files::isRegularFile)
				.filter(path -> path.getFileName().toString().endsWith("Test.class"))
				.filter(path -> !path.getFileName().toString().contains("$"))
				.sorted(Comparator.comparing(Path::toString))
				.toList();
			for (Path file : files)
			{
				String relative = root.relativize(file).toString();
				String className = relative
					.substring(0, relative.length() - ".class".length())
					.replace(file.getFileSystem().getSeparator(), ".")
					.replace('/', '.')
					.replace('\\', '.');
				classes.add(Class.forName(className));
			}
		}

		System.out.println("Discovered " + classes.size() + " JUnit test classes");
		Result result = new JUnitCore().run(classes.toArray(Class<?>[]::new));
		for (Failure failure : result.getFailures())
		{
			System.out.println(failure.toString());
			if (failure.getException() != null)
			{
				failure.getException().printStackTrace(System.out);
			}
		}
		System.out.println("Tests run: " + result.getRunCount()
			+ ", Failures: " + result.getFailureCount()
			+ ", Ignored: " + result.getIgnoreCount());
		// Swing tests can leave the AWT event thread running, which keeps the JVM alive.
		System.exit(result.wasSuccessful() ? 0 : 1);
	}
}
