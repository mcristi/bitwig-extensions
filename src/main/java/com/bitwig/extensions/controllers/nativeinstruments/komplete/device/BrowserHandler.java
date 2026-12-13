package com.bitwig.extensions.controllers.nativeinstruments.komplete.device;

import com.bitwig.extension.controller.api.Action;
import com.bitwig.extension.controller.api.Application;
import com.bitwig.extension.controller.api.BooleanValue;
import com.bitwig.extension.controller.api.BrowserFilterColumn;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorDevice;
import com.bitwig.extension.controller.api.InsertionPoint;
import com.bitwig.extension.controller.api.PopupBrowser;

public class BrowserHandler {
    
    private final PopupBrowser browser;
    private boolean browserOpen;
    private boolean deviceExists;
    private final InsertionPoint insertionPoint;
    private final BooleanValue shiftHeld;
    private final Application application;
    private boolean locationFiltering;
    // A folder step was sent and its effect on the location filter has not been seen yet
    private boolean locationStepPending;
    // The folder changed since the last preset step, so the preset list is new and nothing in it was stepped to yet
    private boolean presetListIsNew;
    private String locationSummary = "";
    private Runnable locationChanged = () -> {
    };
    private static final String TOGGLE_FAVORITE_ACTION = "toggle_favorite";
    private static final String FOCUS_FILE_LIST_ACTION = "focus_file_list";
    private static final String FOCUS_LOCATION_COLUMN_ACTION = "focus_location_column";
    private static final String TOGGLE_SHOW_FAVORITES_ACTION = "toggle_show_favorites";
    
    public BrowserHandler(final ControllerHost host, final Application application, final CursorDevice device,
        final BooleanValue shiftHeld) {
        this.application = application;
        this.browser = host.createPopupBrowser();
        this.browser.exists().addValueObserver(this::handleExists);
        device.exists().addValueObserver(this::handleDeviceExists);
        insertionPoint = device.replaceDeviceInsertionPoint();
        this.shiftHeld = shiftHeld;
        browser.shouldAudition().markInterested();
        final BrowserFilterColumn locationColumn = browser.locationColumn();
        locationColumn.isFiltering().addValueObserver(filtering -> {
            locationFiltering = filtering;
            locationChanged.run();
        });
        locationColumn.filterSummary().addValueObserver(summary -> {
            locationSummary = summary;
            if (locationStepPending) {
                locationStepPending = false;
                presetListIsNew = true;
            }
            locationChanged.run();
        });
    }
    
    /** Sets what to run when the folder chosen in the location filter changes. */
    public void setLocationChangedListener(final Runnable listener) {
        this.locationChanged = listener;
    }
    
    /** The folder chosen in the browser's location filter, empty while the browser is closed or shows all locations. */
    public String getLocationName() {
        return browserOpen && locationFiltering ? locationSummary : "";
    }
    
    private void handleDeviceExists(final boolean exists) {
        this.deviceExists = exists;
    }
    
    public BooleanValue isOpen() {
        return this.browser.exists();
    }
    
    private void handleExists(final boolean exists) {
        this.browserOpen = exists;
        locationStepPending = false;
        presetListIsNew = false;
        locationChanged.run();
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
            incrementSelection(1);
        }
    }
    
    public void navigatePrevious() {
        if (!browserOpen) {
            insertionPoint.browse();
            //host.scheduleTask(() -> browser.selectPreviousFile(), 100);
        } else {
            incrementSelection(-1);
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
    public void toggleFavorite() {
        // The favorite action only acts while the preset list has keyboard focus
        invokeBrowserAction(FOCUS_FILE_LIST_ACTION);
        invokeBrowserAction(TOGGLE_FAVORITE_ACTION);
    }
    
    /** Switches the browser between listing only the favorites and listing everything, by Bitwig's action for it. */
    public void toggleShowOnlyFavorites() {
        invokeBrowserAction(TOGGLE_SHOW_FAVORITES_ACTION);
    }
    
    private void invokeBrowserAction(final String actionId) {
        if (!browserOpen) {
            return;
        }
        final Action action = application.getAction(actionId);
        if (action != null) {
            action.invoke();
        }
    }
    
    /**
     * Steps through the folders of the browser's location filter, to narrow the listed presets: focuses the location
     * list and steps with the arrow keys, which start from the folder the browser shows as selected.
     */
    public void incrementLocation(final int inc) {
        if (!browserOpen) {
            return;
        }
        invokeBrowserAction(FOCUS_LOCATION_COLUMN_ACTION);
        locationStepPending = true;
        final int repeats = Math.abs(inc);
        for (int i = 0; i < repeats; i++) {
            if (inc > 0) {
                application.arrowKeyDown();
            } else {
                application.arrowKeyUp();
            }
        }
    }
    
    public void incrementSelection(final int inc) {
        if (!browserOpen) {
            return;
        }
        // Focus the preset list, so that the browser shows where the selection moves
        invokeBrowserAction(FOCUS_FILE_LIST_ACTION);
        int repeats = Math.abs(inc);
        locationStepPending = false;
        if (presetListIsNew) {
            // After a folder change the first step goes to the first preset of the new list; "next" would skip it
            presetListIsNew = false;
            browser.selectFirstFile();
            repeats--;
        }
        for (int i = 0; i < repeats; i++) {
            if (inc > 0) {
                browser.selectNextFile();
            } else {
                browser.selectPreviousFile();
            }
        }
    }
    
}
