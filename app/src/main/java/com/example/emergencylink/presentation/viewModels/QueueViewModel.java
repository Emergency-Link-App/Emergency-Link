package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.IncidentQueueService;
import com.example.emergencylink.business.util.QueueListener;
import com.example.emergencylink.objects.QueueEntry;

import java.util.LinkedList;

/**
 * View model for the queue screen. It subscribes to {@link IncidentQueueService} and passes
 * every new queue to the screen, already in display order, so the screen only has to show it.
 */
public class QueueViewModel extends ViewModel implements QueueListener {

    private final IncidentQueueService queueService;
    private final MutableLiveData<LinkedList<QueueEntry>> queue =
            new MutableLiveData<>(new LinkedList<>());

    /**
     * Creates the view model and subscribes to the queue. The service sends the current
     * queue straight away, so the screen is never empty because of timing.
     * @param queueService the business-layer queue to listen to
     */
    public QueueViewModel(IncidentQueueService queueService) {
        this.queueService = queueService;
        queueService.subscribe(this);
    }

    /**
     * Called by the queue service whenever the queue or its estimates change. Uses postValue
     * because the change can be announced from whichever thread saved the incident or user.
     * @param entries the queue, most urgent first
     */
    @Override
    public void onQueueChanged(LinkedList<QueueEntry> entries) {
        queue.postValue(entries);
    }

    /**
     * @return the queue, most urgent first; observe it to keep the screen up to date
     */
    public LiveData<LinkedList<QueueEntry>> getQueue() {
        return queue;
    }

    /** Stops listening when the screen is gone, so the service does not keep this view model alive. */
    @Override
    protected void onCleared() {
        queueService.unsubscribe(this);
        super.onCleared();
    }

    // Defines how Android creates the ViewModel.
    public static final ViewModelInitializer<QueueViewModel> initializer = new ViewModelInitializer<>(
            QueueViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);
                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }
                return new QueueViewModel(app.getIncidentQueueService());
            }
    );
}