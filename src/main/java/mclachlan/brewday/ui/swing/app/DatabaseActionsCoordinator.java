package mclachlan.brewday.ui.swing.app;

import java.awt.Component;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import mclachlan.brewday.db.Database;
import static mclachlan.brewday.util.StringUtils.getUiString;

/**
 * Routes Save All and Undo All from list screens through the application frame
 * when the frame is open, so every screen uses the same background operation and
 * refreshes the whole application. Without a frame, the screen's own database
 * port runs on a background worker.
 */
public final class DatabaseActionsCoordinator
{
	public interface Actions
	{
		void saveAll();

		void undoAll();
	}

	public interface DatabaseOperation
	{
		void run() throws Exception;
	}

	private static Actions actions;

	private DatabaseActionsCoordinator()
	{
	}

	public static void register(Actions registered)
	{
		actions = registered;
	}

	public static void unregister(Actions registered)
	{
		if (actions == registered)
		{
			actions = null;
		}
	}

	/**
	 * Saves after the caller has confirmed. Returns true when a registered frame handled the request.
	 */
	public static boolean requestSaveAll()
	{
		if (actions == null)
		{
			return false;
		}
		actions.saveAll();
		return true;
	}

	/**
	 * Reloads after the caller has confirmed. Returns true when a registered frame handled the request.
	 */
	public static boolean requestUndoAll()
	{
		if (actions == null)
		{
			return false;
		}
		actions.undoAll();
		return true;
	}

	/**
	 * Runs a screen-local database operation off the event thread, then refreshes on the event thread.
	 */
	public static void runInBackground(
		Component parent,
		DirtyStateService dirtyState,
		DatabaseOperation operation,
		Runnable afterSuccess)
	{
		new SwingWorker<Void, Void>()
		{
			@Override
			protected Void doInBackground() throws Exception
			{
				operation.run();
				return null;
			}

			@Override
			protected void done()
			{
				try
				{
					get();
					dirtyState.clear();
					if (afterSuccess != null)
					{
						afterSuccess.run();
					}
				}
				catch (InterruptedException e)
				{
					Thread.currentThread().interrupt();
				}
				catch (ExecutionException e)
				{
					Throwable cause = e.getCause() != null ? e.getCause() : e;
					SwingUiErrors.showError(parent, cause, getUiString("ui.error"));
				}
			}
		}.execute();
	}

	public static DatabaseOperation databaseSave()
	{
		return () -> Database.getInstance().saveAll();
	}

	public static DatabaseOperation databaseLoad()
	{
		return () -> Database.getInstance().loadAll();
	}
}
