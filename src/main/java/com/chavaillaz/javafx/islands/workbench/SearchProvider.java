package com.chavaillaz.javafx.islands.workbench;

import java.util.List;

import com.chavaillaz.javafx.islands.action.Action;

/**
 * Finds what the application holds for the search of the actions, such as its records or files, which the search lists
 * after the actions found, as actions opening them.
 * <p>
 * The search asks it on the thread of JavaFX each time the words typed change, so that it answers from what the
 * application has at hand, such as the records it loaded. A provider failing is logged, and left out of the search.
 *
 * @see Workbench#getSearchProviders()
 */
@FunctionalInterface
public interface SearchProvider {

    /**
     * Finds what the words typed stand for.
     *
     * @param query the words typed, neither blank nor surrounded by spaces
     * @return the actions opening what it found, the best first
     */
    List<Action> search(String query);
}
