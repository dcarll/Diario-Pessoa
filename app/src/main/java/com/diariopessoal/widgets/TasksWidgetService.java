package com.diariopessoal.widgets;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import com.diariopessoal.R;
import com.diariopessoal.database.DatabaseHelper;
import com.diariopessoal.database.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TasksWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new TasksRemoteViewsFactory(this.getApplicationContext());
    }

    class TasksRemoteViewsFactory implements RemoteViewsFactory {
        private Context context;
        private List<Task> tasks = new ArrayList<>();

        public TasksRemoteViewsFactory(Context context) {
            this.context = context;
        }

        @Override
        public void onCreate() {}

        @Override
        public void onDataSetChanged() {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            String today = sdf.format(Calendar.getInstance().getTime());
            tasks = DatabaseHelper.getInstance(context).getTasksByDate(today);
        }

        @Override
        public void onDestroy() {}

        @Override
        public int getCount() {
            return tasks.size();
        }

        @Override
        public RemoteViews getViewAt(int position) {
            if (position >= tasks.size()) return null;
            Task task = tasks.get(position);
            RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.item_widget_list);
            rv.setTextViewText(R.id.widget_item_title, task.getTitle());
            rv.setTextViewText(R.id.widget_item_desc, task.getTime() + (task.isCompleted() ? " [OK]" : ""));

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
