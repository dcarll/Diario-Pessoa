package com.diariopessoal.widgets;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import com.diariopessoal.R;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Event;

import java.util.ArrayList;
import java.util.List;

public class EventsWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new EventsRemoteViewsFactory(this.getApplicationContext());
    }

    class EventsRemoteViewsFactory implements RemoteViewsFactory {
        private Context context;
        private List<Event> events = new ArrayList<>();

        public EventsRemoteViewsFactory(Context context) {
            this.context = context;
        }

        @Override
        public void onCreate() {}

        @Override
        public void onDataSetChanged() {
            events = DatabaseHelper.getInstance(context).getAllEvents();
        }

        @Override
        public void onDestroy() {}

        @Override
        public int getCount() {
            return events.size();
        }

        @Override
        public RemoteViews getViewAt(int position) {
            if (position >= events.size()) return null;
            Event event = events.get(position);
            RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.item_widget_list);
            rv.setTextViewText(R.id.widget_item_title, event.getTitle());
            rv.setTextViewText(R.id.widget_item_desc, event.getDate() + " " + event.getTime());

            Intent fillInIntent = new Intent();
            rv.setOnClickFillInIntent(R.id.widget_item_title, fillInIntent);

            return rv;
        }

        @Override
        public RemoteViews getLoadingView() { return null; }

        @Override
        public int getViewTypeCount() { return 1; }

        @Override
        public long getItemId(int position) { return position; }

        @Override
        public boolean hasStableIds() { return true; }
    }
}
