package com.example.emergencylink.business.util;

import com.example.emergencylink.objects.QueueEntry;

import java.util.LinkedList;

/**
 * Implemented by anything that wants the incident queue pushed to it whenever it changes.
 */
public interface QueueListener {

    /**
     * Called when the queue or its estimates have changed.
     * @param queue the whole queue, most urgent first.
     */
    void onQueueChanged(LinkedList<QueueEntry> queue);
}