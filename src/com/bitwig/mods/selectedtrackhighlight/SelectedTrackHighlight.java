package com.bitwig.mods.selectedtrackhighlight;

import bitwig.obf.aZA; // updates the track headers when the selected tracks change
import bitwig.obf.iok; // a colour
import bitwig.obf.pPb;
import bitwig.obf.uaK; // the selected tracks
import bml.api.Arg;
import bml.api.At;
import bml.api.Hook;
import bml.api.This;
import com.bitwig.base.geom.DlD; // a rectangle of longs
import com.bitwig.flt.document.core.iface.WSA; // a track
import com.bitwig.flt.widget.core.timeline.THB; // a track's lane in the Arranger
import com.bitwig.flt.widget.core.timeline.wUk; // the base of timeline widgets
import com.bitwig.graphics.SYo; // the canvas
import com.bitwig.ramona.core.OLR; // a document object

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Bitwig repaints a lane when the Arranger's selection (clips) changes, but not when that of the
 * tracks does: the headers alone follow it. So the lanes painted are noted, to repaint them too.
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

    @Hook(id = "track-selected", target = aZA.class, method = "cfM(LpPb;Lcom/bitwig/ramona/core/OLR;I)V", at = At.ENTRY)
    public static void trackSelected(@Arg(0) pPb list, @Arg(1) OLR item, @Arg(2) int index) {
        repaintLanes();
    }

    @Hook(id = "track-deselected", target = aZA.class, method = "MRY(LpPb;Lcom/bitwig/ramona/core/OLR;I)V", at = At.ENTRY)
    public static void trackDeselected(@Arg(0) pPb list, @Arg(1) OLR item, @Arg(2) int index) {
        repaintLanes();
    }

    /** Only marks them: they are painted later, with the selection already changed. */
    private static void repaintLanes() {
        for (final THB lane : new ArrayList<>(LANES)) {
            lane.qlO();
        }
    }

    /** As its header shows it; with no track selected, the one last worked on, such as a selected clip's. */
    private static boolean isSelected(THB lane) {
        final WSA track = lane.som();
        if (track == null) {
            return false;
        }
        final uaK tracks = lane.lr_().Z1C().wGc();
        return tracks.FzB().isEmpty() ? lane.mB_().RDJ().LIK() == track : tracks.TtY((OLR) track);
    }
}
