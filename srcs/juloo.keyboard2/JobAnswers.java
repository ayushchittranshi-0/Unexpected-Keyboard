package juloo.keyboard2;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Storage for the answers shown in "Job mode": prepared answers to common
    job application questions (name, salary, previous roles...) that can be
    entered with a single tap. */
public final class JobAnswers
{
  static final String PREFS_NAME = "job_answers";
  static final String PREF_ENTRIES = "entries";

  public static final class Entry
  {
    /** Short name shown in the list, for example "Salary". */
    public String label;
    /** The text that is typed when the entry is selected. */
    public String text;

    public Entry(String label, String text)
    {
      this.label = label;
      this.text = text;
    }
  }

  /** Returns an empty list if the storage is not available, for example in
      direct-boot mode. */
  public static List<Entry> load(Context ctx)
  {
    List<Entry> entries = new ArrayList<Entry>();
    try
    {
      String s = prefs(ctx).getString(PREF_ENTRIES, null);
      if (s == null)
        return entries;
      JSONArray arr = new JSONArray(s);
      for (int i = 0; i < arr.length(); i++)
      {
        JSONObject o = arr.getJSONObject(i);
        entries.add(new Entry(o.optString("label", ""), o.optString("text", "")));
      }
    }
    catch (Exception _e) {}
    return entries;
  }

  public static void save(Context ctx, List<Entry> entries)
  {
    try
    {
      JSONArray arr = new JSONArray();
      for (Entry e : entries)
      {
        JSONObject o = new JSONObject();
        o.put("label", e.label);
        o.put("text", e.text);
        arr.put(o);
      }
      prefs(ctx).edit().putString(PREF_ENTRIES, arr.toString()).apply();
    }
    catch (Exception _e) {}
  }

  static SharedPreferences prefs(Context ctx)
  {
    return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
  }
}
