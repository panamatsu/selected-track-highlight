package com.bitwig.mods.selectedtrackhighlight;

import bitwig.obf.beB; // a listener to a list's changes
import bitwig.obf.foz; // a listener to a value
import bitwig.obf.iok; // a colour
import bitwig.obf.pPb; // a list that tells its listeners of changes
import bitwig.obf.uaK; // the selected tracks
import bitwig.obf.zRo; // a selection: the list its listeners are added to
import bml.api.Arg;
import bml.api.At;
import bml.api.Hook;
import bml.api.This;
import com.bitwig.base.geom.DlD; // a rectangle of longs
import com.bitwig.flt.document.core.iface.WSA; // a track
import com.bitwig.flt.widget.core.timeline.THB; // a track's lane in the Arranger
import com.bitwig.flt.widget.core.timeline.wUk; // the base of timeline widgets
import com.bitwig.flt.widget.core.timeline.zLs; // a group track's lane in the Arranger
import com.bitwig.graphics.SYo; // the canvas
import com.bitwig.ramona.core.OLR; // a document object

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Bitwig repaints a lane when the Arranger's selection (clips) changes, but not when that of the
 * tracks does: the headers alone follow it. So the lanes painted are noted, and repainted whenever
 * the track selection tells its listeners of a change.
 */
public final class SelectedTrackHighlight {
    /** How much white is laid over the background. */
    private static final float STRENGTH = 0.07f;

    private static final Set<THB> LANES = Collections.newSetFromMap(new WeakHashMap<>());

    private SelectedTrackHighlight() {
    }

    /** Runs once the lane's own background is painted, before its grid and clips. */
    @Hook(id = "lane-background", target = wUk.class,
            method = "cfM(Lcom/bitwig/graphics/SYo;DDLcom/bitwig/base/geom/DlD;)V", at = At.ENTRY)
    public static void laneBackground(@This wUk lane, @Arg(0) SYo canvas, @Arg(3) DlD area) {
        if (!(lane instanceof THB)) {
            return;
        }
        LANES.add((THB) lane);
        if (isSelected((THB) lane)) {
            canvas.cfM((double) area.FzB(), (double) area.IwV(), (double) area.UNj(), (double) area.hUR(),
                    iok.MRY.cfM(STRENGTH)); // white
        }
    }

    /**
     * Listens to the track selection itself, not to one of its viewers (the track headers' listener was
     * hooked before, and missed changes it was not told of). The selection is a list of its own: any
     * change to it, from the Arranger, the Mixer, keys or a controller, goes through these listeners.
     * Its cursor track, the one used when nothing is selected, is told apart by a value listener.
     */
    private static void watch(uaK tracks) {
        if (!(tracks instanceof zRo) || !WATCHED.add(tracks)) {
            return;
        }
        ((zRo) tracks).cfM(LIST_LISTENER);
        tracks.cfM(CURSOR_LISTENER);
    }

    private static final Set<uaK> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());

    private static final foz CURSOR_LISTENER = event -> repaintLanes();

    private static final beB LIST_LISTENER = new beB() {
        @Override
        public void addedAsListenerTo(pPb list) {
        }

        @Override
        public void aboutToRemoveAsListenerFrom(pPb list) {
        }

        @Override
        public void insertedItems(pPb list, int from, int count) {
            repaintLanes();
        }

        @Override
        public void aboutToRemoveItems(pPb list, int from, int count) {
            repaintLanes();
        }

        @Override
        public void aboutToChangeItems(pPb list, int from, int count) {
        }

        @Override
        public void changedItems(pPb list, int from, int count) {
            repaintLanes();
        }
    };

    /** Only marks them: they are painted later, with the selection already changed. */
    private static void repaintLanes() {
        for (final THB lane : new ArrayList<>(LANES)) {
            lane.qlO();
        }
    }

    /**
     * As its header shows it; a group's lane belongs to the group's inner master track, so the group track
     * itself is the one looked up. With no track selected, the one last worked on, such as a selected clip's.
     */
    private static boolean isSelected(THB lane) {
        final WSA track = lane instanceof zLs && ((zLs) lane).mas() != null ? ((zLs) lane).mas() : lane.som();
        if (track == null) {
            return false;
        }
        final uaK tracks = lane.lr_().Z1C().wGc();
        watch(tracks);
        return tracks.FzB().isEmpty() ? lane.mB_().RDJ().LIK() == track : tracks.TtY((OLR) track);
    }
}
