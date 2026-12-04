import io
import os
import mysql.connector
import pandas as pd
import plotly.express as px
import streamlit as st

st.set_page_config(
    page_title="Bermeo Salmenta · Aginte-koadroa",
    page_icon="📊",
    layout="wide",
    initial_sidebar_state="expanded",
)

# Korporazio estilo bateratua (Navy #003366 / Sky #0284c7 / Slate)
st.markdown(
    """
    <style>
    .stApp {
        background-color: #f1f5f9;
    }
    .hero-banner {
        background: linear-gradient(135deg, #003366 0%, #0f172a 100%);
        color: #ffffff;
        padding: 1.5rem 2rem;
        border-radius: 14px;
        margin-bottom: 1.4rem;
        box-shadow: 0 4px 16px rgba(15, 23, 42, 0.12);
        border: 1px solid rgba(56, 189, 248, 0.25);
    }
    .hero-badge {
        display: inline-block;
        background: rgba(56, 189, 248, 0.18);
        color: #7dd3fc;
        font-size: 0.72rem;
        font-weight: 700;
        letter-spacing: 0.08em;
        padding: 0.22rem 0.65rem;
        border-radius: 999px;
        margin-bottom: 0.45rem;
    }
    .hero-title {
        font-size: 1.75rem;
        font-weight: 800;
        margin: 0;
        line-height: 1.2;
    }
    .hero-sub {
        color: #cbd5e1;
        font-size: 0.92rem;
        margin-top: 0.35rem;
        margin-bottom: 0;
    }
    div[data-testid="stMetric"] {
        background-color: #ffffff;
        border: 1px solid #e2e8f0;
        border-top: 4px solid #0284c7;
        border-radius: 12px;
        padding: 1rem 1.15rem;
        box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
    }
    div[data-testid="stMetric"] label {
        color: #64748b !important;
        font-weight: 700 !important;
        font-size: 0.78rem !important;
        text-transform: uppercase;
        letter-spacing: 0.04em;
    }
    div[data-testid="stMetricValue"] {
        color: #0f172a !important;
        font-weight: 800 !important;
    }
    .section-card {
        background-color: #ffffff;
        border: 1px solid #e2e8f0;
        border-radius: 12px;
        padding: 1rem 1.25rem 0.6rem 1.25rem;
        box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
        margin-bottom: 1rem;
    }
    </style>
    """,
    unsafe_allow_html=True,
)


@st.cache_resource
def init_connection():
    return mysql.connector.connect(
        host=os.environ.get("DB_HOST", "localhost"),
        port=int(os.environ.get("DB_PORT", 3306)),
        user=os.environ.get("DB_USER", "root"),
        password=os.environ.get("DB_PASSWORD", "rootpassword"),
        database=os.environ.get("DB_NAME", "salmentak_bermeo"),
    )


try:
    conn = init_connection()
except Exception as e:
    st.error(f"Ezin izan da datu-basearekin konektatu: {e}")
    st.stop()


@st.cache_data(ttl=60)
def run_query(query, params=None):
    conn.ping(reconnect=True, attempts=3, delay=1)
    with conn.cursor(dictionary=True) as cursor:
        cursor.execute(query, params or ())
        return cursor.fetchall()


def to_excel_bytes(df, sheet_name="Txostena"):
    buffer = io.BytesIO()
    with pd.ExcelWriter(buffer, engine="openpyxl") as writer:
        df.to_excel(writer, index=False, sheet_name=sheet_name[:31])
    return buffer.getvalue()


def style_plotly_fig(fig):
    fig.update_layout(
        paper_bgcolor="rgba(0,0,0,0)",
        plot_bgcolor="rgba(0,0,0,0)",
        font=dict(family="Segoe UI, sans-serif", color="#1e293b", size=12),
        margin=dict(l=16, r=16, t=20, b=16),
        hoverlabel=dict(bgcolor="#0f172a", font_color="#ffffff", font_size=12),
    )
    fig.update_xaxes(showgrid=False, linecolor="#cbd5e1")
    fig.update_yaxes(gridcolor="#e2e8f0", griddash="dot", linecolor="#cbd5e1")
    return fig


st.markdown(
    """
    <div class="hero-banner">
        <div class="hero-badge">BERMEOKO UDALA · ANALITIKA</div>
        <h1 class="hero-title">Salmentak Bermeo — Aginte-koadroa</h1>
        <p class="hero-sub">Enpresaren salmenten bilakaera, stock egoera eta txosten xehatuak denbora errealean.</p>
    </div>
    """,
    unsafe_allow_html=True,
)

with st.sidebar:
    st.header("Iragazkiak")
    date_bounds = run_query(
        "SELECT MIN(data) AS min_d, MAX(data) AS max_d FROM salmenta WHERE bukatuta = TRUE"
    )
    min_d = date_bounds[0]["min_d"] if date_bounds and date_bounds[0]["min_d"] else None
    max_d = date_bounds[0]["max_d"] if date_bounds and date_bounds[0]["max_d"] else None

    if min_d and max_d:
        selected_dates = st.date_input(
            "Data tartea",
            value=(min_d, max_d),
            min_value=min_d,
            max_value=max_d,
        )
    else:
        selected_dates = None

    motak_rows = run_query("SELECT DISTINCT mota FROM produktua ORDER BY mota")
    motak_all = [r["mota"] for r in motak_rows if r.get("mota")]
    selected_motak = st.multiselect("Produktu motak", options=motak_all, default=motak_all)

    st.markdown("---")
    if st.button("🔄 Datuak Eguneratu", use_container_width=True):
        st.cache_data.clear()
        st.rerun()

date_start, date_end = None, None
if isinstance(selected_dates, tuple) and len(selected_dates) == 2:
    date_start, date_end = selected_dates[0], selected_dates[1]

try:
    sales_where = "WHERE s.bukatuta = TRUE"
    sales_params = []
    if date_start and date_end:
        sales_where += " AND s.data BETWEEN %s AND %s"
        sales_params.extend([date_start, date_end])

    total_sales = float(
        run_query(f"SELECT COALESCE(SUM(s.totala), 0) AS total FROM salmenta s {sales_where}", tuple(sales_params))[0]["total"]
        or 0
    )

    if selected_motak:
        placeholders = ",".join(["%s"] * len(selected_motak))
        total_products = run_query(
            f"SELECT COUNT(*) AS total FROM produktua WHERE mota IN ({placeholders})",
            tuple(selected_motak),
        )[0]["total"]
        low_stock = run_query(
            f"SELECT COUNT(*) AS total FROM produktua WHERE stock <= stock_minimoa AND mota IN ({placeholders})",
            tuple(selected_motak),
        )[0]["total"]
    else:
        total_products = 0
        low_stock = 0

    total_users = run_query("SELECT COUNT(*) AS total FROM erabiltzailea")[0]["total"]

    col1, col2, col3, col4 = st.columns(4)
    with col1:
        st.metric(label="Salmentak Guztira (€)", value=f"{total_sales:,.2f} €")
    with col2:
        st.metric(label="Produktu Kopurua", value=total_products)
    with col3:
        st.metric(
            label="Stock Baxua (Alerta)",
            value=low_stock,
            delta="- Kontuz!" if low_stock > 0 else "Ongi",
            delta_color="inverse",
        )
    with col4:
        st.metric(label="Erabiltzaileak", value=total_users)

    st.markdown("<br>", unsafe_allow_html=True)

    col_chart1, col_chart2 = st.columns(2)

    with col_chart1:
        st.markdown('<div class="section-card">', unsafe_allow_html=True)
        st.subheader("📈 Salmenten Bilakaera")
        sales_data = run_query(
            f"SELECT s.data, SUM(s.totala) AS eguneko_salmenta FROM salmenta s {sales_where} GROUP BY s.data ORDER BY s.data",
            tuple(sales_params),
        )
        if sales_data:
            df_sales = pd.DataFrame(sales_data)
            fig_sales = px.area(
                df_sales,
                x="data",
                y="eguneko_salmenta",
                markers=True,
                labels={"data": "Data", "eguneko_salmenta": "Salmentak (€)"},
                color_discrete_sequence=["#0284c7"],
            )
            fig_sales.update_traces(line=dict(width=3), fillcolor="rgba(2, 132, 199, 0.14)")
            fig_sales.update_layout(xaxis_title="Data", yaxis_title="Salmentak (€)")
            st.plotly_chart(style_plotly_fig(fig_sales), use_container_width=True)
        else:
            st.info("Ez dago salmenta daturik hautatutako tartean.")
        st.markdown("</div>", unsafe_allow_html=True)

    with col_chart2:
        st.markdown('<div class="section-card">', unsafe_allow_html=True)
        st.subheader("🏆 Gehien Saldutako Produktuak")
        if selected_motak:
            placeholders = ",".join(["%s"] * len(selected_motak))
            top_products_q = f"""
                SELECT CONCAT(p.idProduktua, ' - ', p.produktuIzena) AS produktua,
                       SUM(sd.kantitatea) AS kantitatea
                FROM saldu_da sd
                JOIN salmenta s ON sd.idSalmenta = s.idSalmenta
                JOIN produktua p ON sd.idProduktua = p.idProduktua
                {sales_where} AND p.mota IN ({placeholders})
                GROUP BY p.idProduktua, p.produktuIzena
                ORDER BY kantitatea DESC LIMIT 6
            """
            top_products_data = run_query(top_products_q, tuple(sales_params + selected_motak))
        else:
            top_products_data = []

        if top_products_data:
            df_top = pd.DataFrame(top_products_data)
            fig_top = px.bar(
                df_top,
                x="kantitatea",
                y="produktua",
                orientation="h",
                labels={"kantitatea": "Saldutako Kantitatea", "produktua": "Artikulua"},
                color="kantitatea",
                color_continuous_scale=["#38bdf8", "#0284c7", "#003366"],
            )
            fig_top.update_layout(yaxis={"categoryorder": "total ascending"}, coloraxis_showscale=False)
            st.plotly_chart(style_plotly_fig(fig_top), use_container_width=True)
        else:
            st.info("Ez dago produktu salmentarik iragazki hauekin.")
        st.markdown("</div>", unsafe_allow_html=True)

    tab_sales, tab_alerts, tab_mix = st.tabs(
        ["🧾 Salmenten Xehetasunak", "⚠️ Stock Alertak", "📦 Produktuen Banaketa"]
    )

    with tab_sales:
        sales_detail_q = f"""
            SELECT s.idSalmenta AS `ID Salmenta`,
                   s.data AS `Data`,
                   e.erabiltzaileIzena AS `Saltzailea`,
                   COALESCE(p.idProduktua, '-') AS `ID Artikulua`,
                   COALESCE(p.produktuIzena, '-') AS `Artikulua`,
                   COALESCE(p.deskribapena, '-') AS `Artikuluaren Deskribapena`,
                   COALESCE(sd.kantitatea, 0) AS `Kantitatea`,
                   COALESCE(sd.prezioa, 0.0) AS `Prezioa (€)`,
                   COALESCE(sd.kantitatea * sd.prezioa, 0.0) AS `Subtotala (€)`,
                   s.totala AS `Salmenta Totala (€)`
            FROM salmenta s
            JOIN erabiltzailea e ON s.idSaltzailea = e.idErabiltzailea
            LEFT JOIN saldu_da sd ON s.idSalmenta = sd.idSalmenta
            LEFT JOIN produktua p ON sd.idProduktua = p.idProduktua
            {sales_where}
            ORDER BY s.data DESC, s.idSalmenta DESC, p.idProduktua ASC
        """
        sales_details = run_query(sales_detail_q, tuple(sales_params))
        if sales_details:
            df_details = pd.DataFrame(sales_details)
            st.dataframe(df_details, use_container_width=True, hide_index=True)
            st.download_button(
                label="📥 Deskargatu Salmentak Excel-ean (.xlsx)",
                data=to_excel_bytes(df_details, "Salmentak"),
                file_name="bermeo_salmentak_txostena.xlsx",
                mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            )
        else:
            st.info("Ez dago salmenta xehetasunik.")

    with tab_alerts:
        if selected_motak:
            placeholders = ",".join(["%s"] * len(selected_motak))
            stock_alert_q = f"""
                SELECT idProduktua, produktuIzena, deskribapena, stock, stock_minimoa, mota
                FROM produktua
                WHERE stock <= stock_minimoa AND mota IN ({placeholders})
                ORDER BY (stock - stock_minimoa) ASC
            """
            stock_alerts = run_query(stock_alert_q, tuple(selected_motak))
        else:
            stock_alerts = []
        if stock_alerts:
            df_alerts = pd.DataFrame(stock_alerts)
            st.dataframe(df_alerts, use_container_width=True, hide_index=True)
        else:
            st.success("Produktu guztiak stock minimoaren gainetik daude. Ez dago alertarik.")

    with tab_mix:
        if selected_motak:
            placeholders = ",".join(["%s"] * len(selected_motak))
            product_type_q = f"SELECT mota, COUNT(*) AS kopurua FROM produktua WHERE mota IN ({placeholders}) GROUP BY mota"
            type_data = run_query(product_type_q, tuple(selected_motak))
        else:
            type_data = []
        if type_data:
            df_type = pd.DataFrame(type_data)
            fig_pie = px.pie(
                df_type,
                values="kopurua",
                names="mota",
                hole=0.45,
                color_discrete_sequence=["#003366", "#0284c7", "#38bdf8", "#10b981", "#f59e0b", "#6366f1", "#64748b"],
            )
            st.plotly_chart(style_plotly_fig(fig_pie), use_container_width=True)
        else:
            st.info("Ez dago produktu daturik.")

except Exception as e:
    st.error(f"Errorea datuak kargatzean: {e}")
