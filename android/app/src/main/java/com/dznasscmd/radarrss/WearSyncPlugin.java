package com.dznasscmd.radarrss;

import android.util.Log;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.wearable.MessageClient;
import com.google.android.gms.wearable.MessageEvent;
import com.google.android.gms.wearable.Node;
import com.google.android.gms.wearable.PutDataMapRequest;
import com.google.android.gms.wearable.PutDataRequest;
import com.google.android.gms.wearable.Wearable;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

/**
 * Capacitor bridge pushing RadarRSS state from the Android phone app to the Galaxy Watch 7
 * via Google Play Services Wearable Data Layer and forwarding watch actions back to JS.
 */
@CapacitorPlugin(name = "WearSync")
public class WearSyncPlugin extends Plugin implements MessageClient.OnMessageReceivedListener {
    private static final String TAG = "RadarRSS-WearSync";
    private static final String PATH_PREFIX = "/radarrss/";
    private static final String PATH_REQUEST_SYNC = "/radarrss/request_sync";
    private static final String PATH_TOGGLE_BOOKMARK = "/radarrss/toggle_bookmark";
    private static final String KEY_PAYLOAD = "payload_json";
    private static final String KEY_UPDATED_AT = "updated_at";

    private boolean listenerAttached = false;

    @Override
    public void load() {
        attachListener();
    }

    @Override
    protected void handleOnResume() {
        super.handleOnResume();
        attachListener();
    }

    @Override
    protected void handleOnDestroy() {
        if (listenerAttached) {
            try {
                Wearable.getMessageClient(getContext()).removeListener(this);
            } catch (Exception e) {
                Log.w(TAG, "Failed to detach Wearable listener", e);
            }
            listenerAttached = false;
        }
        super.handleOnDestroy();
    }

    private void attachListener() {
        if (listenerAttached || getContext() == null) return;
        try {
            Wearable.getMessageClient(getContext()).addListener(this);
            listenerAttached = true;
        } catch (Exception e) {
            Log.w(TAG, "Wearable MessageClient unavailable on this device", e);
        }
    }

    @Override
    public void onMessageReceived(MessageEvent messageEvent) {
        String path = messageEvent.getPath();
        if (PATH_REQUEST_SYNC.equals(path)) {
            JSObject event = new JSObject();
            event.put("sourceNodeId", messageEvent.getSourceNodeId());
            notifyListeners("requestSync", event);
        } else if (PATH_TOGGLE_BOOKMARK.equals(path)) {
            try {
                String json = new String(messageEvent.getData(), StandardCharsets.UTF_8);
                JSONObject obj = new JSONObject(json);
                JSObject event = new JSObject();
                event.put("id", obj.optString("id"));
                event.put("bookmarked", obj.optBoolean("bookmarked"));
                notifyListeners("toggleBookmark", event);
            } catch (Exception e) {
                Log.w(TAG, "Invalid toggle_bookmark payload from watch", e);
            }
        }
    }

    @PluginMethod
    public void isWatchConnected(PluginCall call) {
        try {
            Wearable.getNodeClient(getContext()).getConnectedNodes()
                .addOnSuccessListener(nodes -> {
                    JSArray list = new JSArray();
                    for (Node node : nodes) {
                        JSObject n = new JSObject();
                        n.put("id", node.getId());
                        n.put("displayName", node.getDisplayName());
                        n.put("isNearby", node.isNearby());
                        list.put(n);
                    }
                    JSObject ret = new JSObject();
                    ret.put("connected", !nodes.isEmpty());
                    ret.put("nodes", list);
                    call.resolve(ret);
                })
                .addOnFailureListener(e -> {
                    JSObject ret = new JSObject();
                    ret.put("connected", false);
                    ret.put("nodes", new JSArray());
                    call.resolve(ret);
                });
        } catch (Exception e) {
            JSObject ret = new JSObject();
            ret.put("connected", false);
            ret.put("nodes", new JSArray());
            call.resolve(ret);
        }
    }

    @PluginMethod
    public void pushData(PluginCall call) {
        String path = call.getString("path");
        String payload = call.getString("payload");
        if (path == null || !path.startsWith(PATH_PREFIX) || payload == null) {
            call.reject("Invalid Wear Data Layer path or payload");
            return;
        }

        try {
            PutDataMapRequest dataMapRequest = PutDataMapRequest.create(path);
            dataMapRequest.getDataMap().putString(KEY_PAYLOAD, payload);
            dataMapRequest.getDataMap().putLong(KEY_UPDATED_AT, System.currentTimeMillis());
            PutDataRequest request = dataMapRequest.asPutDataRequest();
            request.setUrgent();

            Wearable.getDataClient(getContext()).putDataItem(request)
                .addOnSuccessListener(item -> {
                    JSObject ret = new JSObject();
                    ret.put("ok", true);
                    ret.put("path", path);
                    call.resolve(ret);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Failed to push DataItem to " + path, e);
                    call.reject("Wearable putDataItem failed: " + e.getMessage());
                });
        } catch (Exception e) {
            Log.w(TAG, "Wearable DataClient unavailable", e);
            call.reject("Wearable DataClient unavailable: " + e.getMessage());
        }
    }
}
