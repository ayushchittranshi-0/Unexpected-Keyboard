package juloo.keyboard2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.List;

/** Add, edit and remove the answers shown in the job pane. */
public class JobAnswersActivity extends Activity
{
  List<JobAnswers.Entry> _entries;
  Adapter _adapter;

  @Override
  public void onCreate(Bundle savedInstanceState)
  {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.job_answers_activity);
    _entries = JobAnswers.load(this);
    _adapter = this.new Adapter();
    ListView list = (ListView)findViewById(R.id.job_answers_list);
    list.setAdapter(_adapter);
    list.setOnItemClickListener(new AdapterView.OnItemClickListener()
        {
          @Override
          public void onItemClick(AdapterView<?> _p, View _v, int pos, long _id)
          {
            show_edit_dialog(pos);
          }
        });
  }

  /** Called from [onClick] attributes. */
  public void add_answer(View v)
  {
    show_edit_dialog(-1);
  }

  /** Edit the entry at [pos] or add a new entry if [pos] is [-1]. */
  void show_edit_dialog(final int pos)
  {
    final JobAnswers.Entry existing = (pos >= 0) ? _entries.get(pos) : null;
    int pad = (int)(16 * getResources().getDisplayMetrics().density);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(pad, pad / 2, pad, 0);
    final EditText label = new EditText(this);
    label.setHint(R.string.job_answers_label_hint);
    label.setSingleLine(true);
    label.setInputType(InputType.TYPE_CLASS_TEXT
        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    final EditText text = new EditText(this);
    text.setHint(R.string.job_answers_text_hint);
    text.setInputType(InputType.TYPE_CLASS_TEXT
        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    text.setMinLines(2);
    if (existing != null)
    {
      label.setText(existing.label);
      text.setText(existing.text);
    }
    layout.addView(label);
    layout.addView(text);
    AlertDialog.Builder b = new AlertDialog.Builder(this)
      .setTitle(existing == null ? R.string.job_answers_add
          : R.string.job_answers_edit_title)
      .setView(layout)
      .setPositiveButton(R.string.job_answers_save,
          new DialogInterface.OnClickListener()
          {
            public void onClick(DialogInterface _d, int _w)
            {
              String l = label.getText().toString().trim();
              String t = text.getText().toString();
              if (t.trim().isEmpty())
                return;
              if (l.isEmpty())
                l = t.trim();
              if (existing == null)
                _entries.add(new JobAnswers.Entry(l, t));
              else
              {
                existing.label = l;
                existing.text = t;
              }
              changed();
            }
          })
      .setNegativeButton(android.R.string.cancel, null);
    if (existing != null)
      b.setNeutralButton(R.string.job_answers_delete,
          new DialogInterface.OnClickListener()
          {
            public void onClick(DialogInterface _d, int _w)
            {
              _entries.remove(pos);
              changed();
            }
          });
    b.show();
  }

  void changed()
  {
    JobAnswers.save(this, _entries);
    _adapter.notifyDataSetChanged();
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
    public View getView(int pos, View v, ViewGroup parent)
    {
      if (v == null)
        v = getLayoutInflater().inflate(android.R.layout.simple_list_item_2,
            parent, false);
      JobAnswers.Entry e = _entries.get(pos);
      ((TextView)v.findViewById(android.R.id.text1)).setText(e.label);
      ((TextView)v.findViewById(android.R.id.text2)).setText(e.text);
      return v;
    }
  }
}
