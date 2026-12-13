package com.bitwig.extensions.controllers.nativeinstruments.komplete.device;

import com.bitwig.extension.controller.api.Action;
import com.bitwig.extension.controller.api.Application;
import com.bitwig.extension.controller.api.BooleanValue;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorBrowserFilterItem;
import com.bitwig.extension.controller.api.CursorDevice;
import com.bitwig.extension.controller.api.InsertionPoint;
import com.bitwig.extension.controller.api.PopupBrowser;

public class BrowserHandler {
    
    private final PopupBrowser browser;
    private boolean browserOpen;
    private boolean deviceExists;
    private final InsertionPoint insertionPoint;
    private final BooleanValue shiftHeld;
    private final CursorBrowserFilterItem locationCursor;
    private static final String TOGGLE_FAVORITE_ACTION = "toggle_favorite";
    private static final String FOCUS_FILE_LIST_ACTION = "focus_file_list";
    private static final String TOGGLE_SHOW_FAVORITES_ACTION = "toggle_show_favorites";
    
    public BrowserHandler(final ControllerHost host, final CursorDevice device, final BooleanValue shiftHeld) {
        this.browser = host.createPopupBrowser();
        this.browser.exists().addValueObserver(this::handleExists);
        device.exists().addValueObserver(this::handleDeviceExists);
        insertionPoint = device.replaceDeviceInsertionPoint();
        this.shiftHeld = shiftHeld;
        browser.shouldAudition().markInterested();
        locationCursor = (CursorBrowserFilterItem) browser.locationColumn().createCursorItem();
        locationCursor.exists().markInterested();
        locationCursor.hasPrevious().markInterested();
    }
    
    private void handleDeviceExists(final boolean exists) {
        this.deviceExists = exists;
    }
    
    public BooleanValue isOpen() {
        return this.browser.exists();
    }
    
    private void handleExists(final boolean exists) {
        this.browserOpen = exists;
    }
    
    public void navigateNext() {
        if (shiftHeld.get()) {
            browser.shouldAudition().toggle();
            return;
        }
        if (!browserOpen) {
            insertionPoint.browse();
            //host.scheduleTask(() -> browser.selectNextFile(), 100);
        } else {
            browser.selectNextFile();
        }
    }
    
    public void navigatePrevious() {
        if (!browserOpen) {
            insertionPoint.browse();
            //host.scheduleTask(() -> browser.selectPreviousFile(), 100);
        } else {
            browser.selectPreviousFile();
        }
    }
    
    public boolean canNavigateNext() {
        return deviceExists;
    }
    
    public boolean canNavigatePrevious() {
        return deviceExists;
    }
    
    public void confirm() {
        if (browserOpen) {
            browser.commit();
        }
    }
    
    public void cancel() {
        if (browserOpen) {
            browser.cancel();
        }
    }
    
    /**
     * Adds the preset selected in the browser to the favorites, or removes it from them. The API has no method for
     * it, so this invokes Bitwig's action for it.
     */
    public void toggleFavorite(final Application application) {
        // The favorite action only acts while the preset list has keyboard focus
        invokeBrowserAction(application, FOCUS_FILE_LIST_ACTION);
        invokeBrowserAction(application, TOGGLE_FAVORITE_ACTION);
    }
    
    /** Switches the browser between listing only the favorites and listing everything, by Bitwig's action for it. */
    public void toggleShowOnlyFavorites(final Application application) {
        invokeBrowserAction(application, TOGGLE_SHOW_FAVORITES_ACTION);
    }
    
    private void invokeBrowserAction(final Application application, final String actionId) {
        if (!browserOpen) {
            return;
        }
        final Action action = application.getAction(actionId);
        if (action != null) {
            action.invoke();
        }
    }
    
    /** Steps through the entries (folders) of the browser's location filter, to narrow the listed presets. */
    public void incrementLocation(final int inc) {
        if (!browserOpen) {
            return;
        }
        final int repeats = Math.abs(inc);
        for (int i = 0; i < repeats; i++) {
            if (inc > 0) {
                locationCursor.selectNext();
            } else if (locationCursor.hasPrevious().get()) {
                // Stepping back from the first location leaves the cursor on no item ("All Locations"),
                // from where it cannot step forward again, so it stops at the first location
                locationCursor.selectPrevious();
            }
        }
    }
    
    public void incrementSelection(final int inc) {
        if (!browserOpen) {
            return;
        }
        final int repeats = Math.abs(inc);
        for (int i = 0; i < repeats; i++) {
            if (inc > 0) {
                browser.selectNextFile();
            } else {
                browser.selectPreviousFile();
            }
        }
    }
    
}
