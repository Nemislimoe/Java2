package servlets;

public class HtmlHelper {

    public static final String STYLE = """
        <style>
          @import url('https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;700&family=Manrope:wght@400;600;800&display=swap');

          *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

          :root {
            --bg:      #0d0f14;
            --surface: #151821;
            --card:    #1c2030;
            --border:  #2a3045;
            --accent:  #4f8ef7;
            --accent2: #a78bfa;
            --green:   #34d399;
            --red:     #f87171;
            --yellow:  #fbbf24;
            --text:    #e2e8f0;
            --muted:   #64748b;
            --radius:  12px;
          }

          body {
            font-family: 'Manrope', sans-serif;
            background: var(--bg);
            color: var(--text);
            min-height: 100vh;
            padding: 2rem 1rem;
          }

          .container {
            max-width: 860px;
            margin: 0 auto;
          }

          .breadcrumb {
            font-family: 'JetBrains Mono', monospace;
            font-size: .75rem;
            color: var(--muted);
            margin-bottom: 1.5rem;
          }
          .breadcrumb a { color: var(--accent); text-decoration: none; }
          .breadcrumb a:hover { text-decoration: underline; }

          .card {
            background: var(--card);
            border: 1px solid var(--border);
            border-radius: var(--radius);
            padding: 2rem;
            margin-bottom: 1.5rem;
          }

          h1 {
            font-size: 1.8rem;
            font-weight: 800;
            background: linear-gradient(135deg, var(--accent), var(--accent2));
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
            margin-bottom: .5rem;
          }

          h2 { font-size: 1.2rem; font-weight: 700; color: var(--text); margin-bottom: 1rem; }

          .label {
            font-size: .75rem;
            font-weight: 600;
            color: var(--muted);
            text-transform: uppercase;
            letter-spacing: .08em;
            margin-bottom: .4rem;
            display: block;
          }

          input[type=text], input[type=email], input[type=number], input[type=tel],
          select, textarea {
            width: 100%;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 8px;
            color: var(--text);
            font-family: 'Manrope', sans-serif;
            font-size: .95rem;
            padding: .65rem 1rem;
            outline: none;
            transition: border-color .2s;
            margin-bottom: 1rem;
          }
          input:focus, select:focus { border-color: var(--accent); }

          .btn {
            display: inline-block;
            background: linear-gradient(135deg, var(--accent), #3b7de8);
            color: #fff;
            border: none;
            border-radius: 8px;
            padding: .7rem 1.8rem;
            font-family: 'Manrope', sans-serif;
            font-size: .95rem;
            font-weight: 700;
            cursor: pointer;
            transition: opacity .2s, transform .1s;
            text-decoration: none;
          }
          .btn:hover { opacity: .9; transform: translateY(-1px); }
          .btn.secondary {
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--text);
          }
          .btn.danger {
            background: linear-gradient(135deg, var(--red), #dc2626);
          }

          .badge {
            display: inline-block;
            font-family: 'JetBrains Mono', monospace;
            font-size: .7rem;
            padding: .2rem .6rem;
            border-radius: 4px;
            margin-left: .5rem;
          }
          .badge.blue  { background: #1e3a5f; color: var(--accent); }
          .badge.green { background: #0f2d22; color: var(--green); }
          .badge.red   { background: #2d1010; color: var(--red); }

          .error { color: var(--red); font-size: .85rem; margin-top: -.6rem; margin-bottom: .8rem; }
          .success { color: var(--green); }

          table {
            width: 100%;
            border-collapse: collapse;
            font-family: 'JetBrains Mono', monospace;
            font-size: .9rem;
          }
          th {
            background: var(--surface);
            color: var(--accent);
            padding: .5rem 1rem;
            text-align: left;
            border-bottom: 1px solid var(--border);
          }
          td {
            padding: .5rem 1rem;
            border-bottom: 1px solid var(--border);
          }
          tr:last-child td { border-bottom: none; }
          tr:hover td { background: rgba(79,142,247,.05); }

          .row { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
          .form-group { margin-bottom: .25rem; }

          .checkbox-wrap {
            display: flex;
            align-items: center;
            gap: .6rem;
            margin-bottom: 1rem;
            cursor: pointer;
          }
          .checkbox-wrap input[type=checkbox],
          .checkbox-wrap input[type=radio] {
            width: 18px; height: 18px; margin: 0;
            accent-color: var(--accent);
          }

          .info-grid {
            display: grid;
            grid-template-columns: auto 1fr;
            gap: .5rem 1.5rem;
            align-items: center;
          }
          .info-key {
            font-size: .8rem;
            color: var(--muted);
            text-transform: uppercase;
            letter-spacing: .08em;
            font-weight: 600;
          }
          .info-val {
            font-weight: 600;
            color: var(--text);
          }

          blockquote {
            border-left: 4px solid var(--accent);
            padding: 1rem 1.5rem;
            background: var(--surface);
            border-radius: 0 var(--radius) var(--radius) 0;
            font-style: italic;
            font-size: 1.1rem;
            line-height: 1.7;
            color: var(--text);
          }
          blockquote cite {
            display: block;
            margin-top: .8rem;
            font-style: normal;
            font-size: .85rem;
            color: var(--accent);
            font-weight: 600;
          }

          .guess-box {
            text-align: center;
            padding: 2rem;
          }
          .guess-number {
            font-family: 'JetBrains Mono', monospace;
            font-size: 4rem;
            font-weight: 700;
            color: var(--accent);
            display: block;
          }
          .guess-hint {
            font-size: 1.1rem;
            color: var(--muted);
            margin: .5rem 0 1.5rem;
          }
          .guess-history {
            list-style: none;
            display: flex;
            flex-direction: column;
            gap: .4rem;
            margin-bottom: 1rem;
          }
          .guess-history li {
            display: flex;
            align-items: center;
            gap: .5rem;
            font-family: 'JetBrains Mono', monospace;
            font-size: .85rem;
            color: var(--muted);
          }

          .nav-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
            gap: 1rem;
          }
          .nav-card {
            background: var(--card);
            border: 1px solid var(--border);
            border-radius: var(--radius);
            padding: 1.2rem;
            text-decoration: none;
            color: var(--text);
            transition: border-color .2s, transform .15s;
          }
          .nav-card:hover { border-color: var(--accent); transform: translateY(-2px); }
          .nav-card .num {
            font-family: 'JetBrains Mono', monospace;
            font-size: .7rem;
            color: var(--accent);
            margin-bottom: .4rem;
          }
          .nav-card .title { font-weight: 700; font-size: .95rem; }
          .nav-card .desc { font-size: .8rem; color: var(--muted); margin-top: .3rem; }
        </style>
        """;

    public static String page(String title, String body) {
        return """
            <!DOCTYPE html>
            <html lang="uk">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width,initial-scale=1">
              <title>%s — Java Servlets</title>
              %s
            </head>
            <body>
              <div class="container">
                <div class="breadcrumb"><a href="/">← Головна</a></div>
                %s
              </div>
            </body>
            </html>
            """.formatted(title, STYLE, body);
    }
}
