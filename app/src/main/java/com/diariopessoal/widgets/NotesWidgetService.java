package com.diariopessoal.widgets;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import com.diariopessoal.R;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Note;

import java.util.ArrayList;
import java.util.List;

public class NotesWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new NotesRemoteViewsFactory(this.getApplicationContext());
    }

    class NotesRemoteViewsFactory implements RemoteViewsFactory {
        private Context context;
        private List<Note> notes = new ArrayList<>();

        public NotesRemoteViewsFactory(Context context) {
            this.context = context;
        }

        @Override
        public void onCreate() {}

        @Override
        public void onDataSetChanged() {
            notes = DatabaseHelper.getInstance(context).getAllNotes();
        }

        @Override
        public void onDestroy() {}

        @Override
        public int getCount() {
            return notes.size();
        }

        @Override
        public RemoteViews getViewAt(int position) {
            if (position >= notes.size()) return null;
            Note note = notes.get(position);
            RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.item_widget_list);
            rv.setTextViewText(R.id.widget_item_title, note.getTitle());
            rv.setTextViewText(R.id.widget_item_desc, note.getDate());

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
