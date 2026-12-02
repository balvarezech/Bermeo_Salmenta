import io
import os
import mysql.connector
import pandas as pd
import plotly.express as px
import streamlit as st

st.set_page_config(page_title="Salmentak Bermeo Dashboard", page_icon="📊", layout="wide")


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
def run_query(query):
    conn.ping(reconnect=True, attempts=3, delay=1)
    with conn.cursor(dictionary=True) as cursor:
        cursor.execute(query)
        return cursor.fetchall()


def to_excel_bytes(df, sheet_name="Txostena"):
    buffer = io.BytesIO()
    with pd.ExcelWriter(buffer, engine="openpyxl") as writer:
        df.to_excel(writer, index=False, sheet_name=sheet_name[:31])
    return buffer.getvalue()


st.title("📊 Salmentak Bermeo - Aginte-koadroa")
st.markdown("Enpresaren datu garrantzitsuenak modu bisual batean aztertzeko eta Excel-era esportatzeko panela.")

try:
    total_sales_q = "SELECT COALESCE(SUM(totala), 0) as total FROM salmenta WHERE bukatuta = TRUE"
    total_sales = float(run_query(total_sales_q)[0]["total"] or 0)

    total_products_q = "SELECT COUNT(*) as total FROM produktua"
    total_products = run_query(total_products_q)[0]["total"]

    low_stock_q = "SELECT COUNT(*) as total FROM produktua WHERE stock <= stock_minimoa"
    low_stock = run_query(low_stock_q)[0]["total"]

    total_users_q = "SELECT COUNT(*) as total FROM erabiltzailea"
    total_users = run_query(total_users_q)[0]["total"]

    col1, col2, col3, col4 = st.columns(4)
    with col1:
        st.metric(label="Salmentak Guztira (€)", value=f"{total_sales:.2f} €")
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

    st.markdown("---")

    col_chart1, col_chart2 = st.columns(2)

    with col_chart1:
        st.subheader("📈 Salmenten Bilakaera")
        sales_data = run_query(
            "SELECT data, SUM(totala) as eguneko_salmenta FROM salmenta WHERE bukatuta = TRUE GROUP BY data ORDER BY data"
        )
        if sales_data:
            df_sales = pd.DataFrame(sales_data)
            fig_sales = px.line(
                df_sales,
                x="data",
                y="eguneko_salmenta",
                markers=True,
                labels={"data": "Data", "eguneko_salmenta": "Salmentak (€)"},
            )
            fig_sales.update_layout(xaxis_title="Data", yaxis_title="Salmentak (€)")
            st.plotly_chart(fig_sales, use_container_width=True)
        else:
            st.info("Ez dago salmenta daturik.")

    with col_chart2:
        st.subheader("🏆 Gehien Saldutako Produktuak")
        top_products_q = """
            SELECT CONCAT(p.idProduktua, ' - ', p.produktuIzena) AS produktua,
                   SUM(sd.kantitatea) AS kantitatea
            FROM saldu_da sd
            JOIN salmenta s ON sd.idSalmenta = s.idSalmenta
            JOIN produktua p ON sd.idProduktua = p.idProduktua
            WHERE s.bukatuta = TRUE
            GROUP BY p.idProduktua, p.produktuIzena
            ORDER BY kantitatea DESC LIMIT 5
        """
        top_products_data = run_query(top_products_q)
        if top_products_data:
            df_top = pd.DataFrame(top_products_data)
            fig_top = px.bar(
                df_top,
                x="kantitatea",
                y="produktua",
                orientation="h",
                labels={"kantitatea": "Saldutako Kantitatea", "produktua": "Artikulua"},
                color="kantitatea",
                color_continuous_scale=px.colors.sequential.Blues,
            )
            fig_top.update_layout(yaxis={"categoryorder": "total ascending"})
            st.plotly_chart(fig_top, use_container_width=True)
        else:
            st.info("Ez dago produktu salmentarik.")

    st.markdown("---")

    col_stock1, col_stock2 = st.columns(2)

    with col_stock1:
        st.subheader("⚠️ Stock Alerta (Berritu Beharrekoak)")
        stock_alert_q = """
            SELECT idProduktua, produktuIzena, deskribapena, stock, stock_minimoa, mota
            FROM produktua
            WHERE stock <= stock_minimoa
            ORDER BY (stock - stock_minimoa) ASC
        """
        stock_alerts = run_query(stock_alert_q)
        if stock_alerts:
            df_alerts = pd.DataFrame(stock_alerts)
            st.dataframe(df_alerts, use_container_width=True, hide_index=True)
        else:
            st.success("Produktu guztiak stock minimoaren gainetik daude. Ez dago alertarik.")

    with col_stock2:
        st.subheader("📦 Produktuen Banaketa")
        product_type_q = "SELECT mota, COUNT(*) as kopurua FROM produktua GROUP BY mota"
        type_data = run_query(product_type_q)
        if type_data:
            df_type = pd.DataFrame(type_data)
            fig_pie = px.pie(
                df_type,
                values="kopurua",
                names="mota",
                hole=0.4,
                color_discrete_sequence=px.colors.qualitative.Pastel,
            )
            st.plotly_chart(fig_pie, use_container_width=True)
        else:
            st.info("Ez dago produktu daturik.")

    st.markdown("---")
    st.subheader("🧾 Salmenten Xehetasunak (ID Salmenta eta Artikuluaren Deskribapena)")
    sales_detail_q = """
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
        WHERE s.bukatuta = TRUE
        ORDER BY s.data DESC, s.idSalmenta DESC, p.idProduktua ASC
    """
    sales_details = run_query(sales_detail_q)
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

except Exception as e:
    st.error(f"Errorea datuak kargatzean: {e}")

if st.button("Datuak Eguneratu"):
    st.cache_data.clear()
    st.rerun()
