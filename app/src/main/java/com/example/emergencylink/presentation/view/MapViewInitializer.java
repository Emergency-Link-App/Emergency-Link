package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Coordinate;

import org.mapsforge.core.graphics.Bitmap;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.core.model.Point;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.android.util.AndroidUtil;
import org.mapsforge.map.android.view.MapView;
import org.mapsforge.map.layer.cache.TileCache;
import org.mapsforge.map.layer.overlay.Marker;
import org.mapsforge.map.layer.renderer.TileRendererLayer;
import org.mapsforge.map.reader.MapFile;
import org.mapsforge.map.rendertheme.internal.MapsforgeThemes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * Class defines how the maps is drawn, adding items, removing items done here.
 */
public class MapViewInitializer {
    private static final String MAP_ASSET = "Manitoba.map";
    private static final double WINNIPEG_LAT = 49.8951;
    private static final double WINNIPEG_LONG = -97.1384;
    private final MapView mapView;

    private TileCache tileCache;
    private final Bitmap markerBitmap;
    private final Map<Integer, Marker> markers = new HashMap<>();
    private IntConsumer tapListener;

    public MapViewInitializer(Activity activity, MapView mapView){

        //Load the map
        this.mapView = mapView;
        File mapFile = copyAssetIfNeeded(activity, MAP_ASSET);
        mapView.setClickable(true);
        mapView.getMapScaleBar().setVisible(true);
        mapView.setBuiltInZoomControls(true);

        // Mapsforge defaults to a 0px vertical margin, so lift the zoom controls off the bottom edge
        int marginPx = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        mapView.getMapZoomControls().setMarginVertical(marginPx);

        //Build the renderer.
        tileCache = AndroidUtil.createTileCache(activity, "mapcache",
                mapView.getModel().displayModel.getTileSize(), 1f,
                mapView.getModel().frameBufferModel.getOverdrawFactor());


        TileRendererLayer layer = new TileRendererLayer(tileCache, new MapFile(mapFile),
                mapView.getModel().mapViewPosition, AndroidGraphicFactory.INSTANCE);
        layer.setXmlRenderTheme(MapsforgeThemes.DEFAULT);   // 0.25: org.mapsforge.map.rendertheme.internal.MapsforgeThemes
        mapView.getLayerManager().getLayers().add(layer);

        //Set up the view
        mapView.setCenter(new LatLong(WINNIPEG_LAT,WINNIPEG_LONG));
        mapView.setZoomLevel((byte) 12);

        // Build the marker icon once and share it between all markers
        Drawable pin = ContextCompat.getDrawable(activity, R.drawable.ic_map_marker);
        markerBitmap = AndroidGraphicFactory.convertToBitmap(pin);
    }


    /**
     * Clears mapview from resources to free up memory when not in use.
     */
    public void destroy() {
        markers.clear();
        markerBitmap.decrementRefCount();
        mapView.destroyAll();
        AndroidGraphicFactory.clearResourceMemoryCache();
    }

    /**
     * Copies the map asset and outputs a file for use if needed.
     * @param ctx application context (most likely this)
     * @param name (name of the file to be loaded including file type.
     * @return
     */
    private static File copyAssetIfNeeded(Context ctx, String name) {
        File result = new File(ctx.getFilesDir(), name);

        /*
          Check if copy of map already exists and try opening it. If it fails we swallow the exception
          because we will just try to make a new copy immediately after.
         */
        try (AssetFileDescriptor fd = ctx.getAssets().openFd(name)) {      // works because of noCompress "map"
            if (result.exists() && result.length() == fd.getLength()) return result;
        } catch (IOException ignored) { }

        try (InputStream in = ctx.getAssets().open(name); OutputStream os = new FileOutputStream(result)) {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) os.write(buf, 0, n);
        } catch (IOException e) {
            throw new RuntimeException("Failed to copy map asset " + name, e);
        }
        return result;
    }

    /**
     * Places a pin on the map at the given coordinate. If a marker with the same id already
     * exists it is replaced.
     * @param coordinate location of the marker
     * @param id unique key for the marker (e.g. incident id), used later to remove it
     * @return true if the marker was added, false if the coordinate is missing or invalid
     */
    public boolean addMarker(Coordinate coordinate, int id) {
        if (coordinate == null) return false;
        LatLong position;
        try {
            position = new LatLong(coordinate.getLatitude(), coordinate.getLongitude());
        } catch (NullPointerException | IllegalArgumentException e) {
            return false;   // bad or out-of-range lat/long
        }

        //Remove the old marker first, if the incident updated we would rather it not be there than show stale data.
        removeMarker(id);

        // Shift the icon up by half its height so the pin's tip sits on the point
        Marker marker = new Marker(position, markerBitmap, 0, -markerBitmap.getHeight() / 2) {
            @Override
            public boolean onTap(LatLong tapLatLong, Point layerXY, Point tapXY) {
                if (tapListener != null && contains(layerXY, tapXY, mapView)) {
                    tapListener.accept(id);
                    return true;   // consume so markers underneath don't also fire
                }
                return false;
            }
        };
        mapView.getLayerManager().getLayers().add(marker);
        markers.put(id, marker);
        return true;
    }

    /**
     * Sets the callback run when a marker is tapped. Applies to existing and future markers.
     * @param listener receives the id the tapped marker was added with; null disables taps
     */
    public void setOnMarkerTapListener(IntConsumer listener) {
        this.tapListener = listener;
    }

    /**
     * Removes the marker with the given id from the map, if it exists.
     * @param id key used when the marker was added
     */
    public void removeMarker(int id){
        Marker marker = markers.remove(id);
        if (marker != null) mapView.getLayerManager().getLayers().remove(marker);
    }
}
