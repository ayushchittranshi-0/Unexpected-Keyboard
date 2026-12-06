package juloo.keyboard2;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** List of saved job answers, shown in the job pane. Tapping an entry types
    its text into the editor. */
public final class JobAnswersView extends NonScrollListView
{
  List<JobAnswers.Entry> _entries = new ArrayList<JobAnswers.Entry>();
  Adapter _adapter;

  public JobAnswersView(Context ctx, AttributeSet attrs)
  {
    super(ctx, attrs);
    _adapter = this.new Adapter();
    setAdapter(_adapter);
    setOnItemClickListener(new AdapterView.OnItemClickListener()
        {
          @Override
          public void onItemClick(AdapterView<?> _p, View _v, int pos, long _id)
          {
            if (pos >= 0 && pos < _entries.size())
              ClipboardHistoryService.paste(_entries.get(pos).text);
          }
        });
  }

  /** Reload the entries from storage, they might have been edited in
      [JobAnswersActivity]. Returns the number of entries. */
  public int refresh()
  {
    _entries = JobAnswers.load(getContext());
    _adapter.notifyDataSetChanged();
    requestLayout();
    return _entries.size();
  }

  class Adapter extends BaseAdapter
  {
    @Override
    public int getCount() { return _entries.size(); }
    @Override
    public Object getItem(int pos) { return _entries.get(pos); }
    @Override
    public long getItemId(int pos) { return pos; }

    @Override
    public View getView(int pos, View v, ViewGroup _parent)
    {
      if (v == null)
        v = View.inflate(getContext(), R.layout.job_answer_entry, null);
      JobAnswers.Entry e = _entries.get(pos);
      ((TextView)v.findViewById(R.id.job_answer_label)).setText(e.label);
      ((TextView)v.findViewById(R.id.job_answer_text)).setText(e.text);
      return v;
    }
  }
}
