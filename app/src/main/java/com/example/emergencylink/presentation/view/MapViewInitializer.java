package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.drawable.Drawable;

import org.mapsforge.core.model.LatLong;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.android.util.AndroidUtil;
import org.mapsforge.map.android.view.MapView;
import org.mapsforge.map.layer.cache.TileCache;
import org.mapsforge.map.layer.renderer.TileRendererLayer;
import org.mapsforge.map.reader.MapFile;
import org.mapsforge.map.rendertheme.internal.MapsforgeThemes;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Class defines how the maps is drawn, adding items, removing items done here.
 */
public class MapViewInitializer {
    private static final String MAP_ASSET = "Manitoba.map";
    private static final double WINNIPEG_LAT = 49.8951;
    private static final double WINNIPEG_LONG = -97.1384;
    private final MapView mapView;

    private TileCache tileCache;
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

        //Build the rendere.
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
    }


    /**
     * Clears mapview from resources to free up memory when not in use.
     */
    public void destroy() { mapView.destroyAll(); AndroidGraphicFactory.clearResourceMemoryCache(); }

    /**
     * Copies the map asset.
     * @param ctx application context (most likely this)
     * @param name (name of the file to be loaded including file type.
     * @return
     */
    private static File copyAssetIfNeeded(Context ctx, String name) {
        File result = new File(ctx.getFilesDir(), name);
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

    //ToDo: Implement addMarker
    public void addMarker(String id, double lat, double lon, Drawable icon) {

    }

    //ToDo: Implement remove Marker
    public void removeMarker(String id){

    }



}
