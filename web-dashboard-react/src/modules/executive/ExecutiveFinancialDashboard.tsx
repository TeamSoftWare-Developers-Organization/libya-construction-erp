import React from 'react';
import { gql, useQuery } from '@apollo/client';

interface FinancialSummary {
  projectId: string;
  projectName: string;
  contractValueLyd: string | number;
  totalRevenueLyd: string | number;
  totalExpensesLyd: string | number;
  netProfitLyd: string | number;
  profitMarginPct: string | number;
}

interface GetFinancialDashboardResponse {
  allProjectsFinancialDashboard: FinancialSummary[];
}

export const GET_FINANCIAL_DASHBOARD = gql`
  query GetFinancialDashboard {
    allProjectsFinancialDashboard {
      projectId
      projectName
      contractValueLyd
      totalRevenueLyd
      totalExpensesLyd
      netProfitLyd
      profitMarginPct
    }
  }
`;

export const ExecutiveFinancialDashboard: React.FC = () => {
  const { loading, error, data } = useQuery<GetFinancialDashboardResponse>(GET_FINANCIAL_DASHBOARD);

  if (loading) {
    return <div className="p-6 text-right">جاري تحميل المؤشرات المالية للمشاريع...</div>;
  }
  if (error) {
    return <div className="p-6 text-red-600 text-right">خطأ في الاتصال بالخادم: {error.message}</div>;
  }

  const projects = data?.allProjectsFinancialDashboard ?? [];

  return (
    <div dir="rtl" className="p-6 bg-slate-50 min-h-screen font-sans">
      <h1 className="text-2xl font-bold text-slate-800 mb-6">
        لوحة الرقابة المالية ومراكز التكلفة (بالدينار الليبي LYD)
      </h1>

      <div className="overflow-x-auto bg-white rounded-xl shadow-sm border border-slate-200">
        <table className="w-full text-right border-collapse">
          <thead className="bg-slate-800 text-white">
            <tr>
              <th className="p-4">اسم المشروع</th>
              <th className="p-4">القيمة التعاقدية</th>
              <th className="p-4">الإيرادات المعتمدة</th>
              <th className="p-4">التكاليف الفعلية</th>
              <th className="p-4">صافي الربح</th>
              <th className="p-4">هامش الربح</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {projects.map((proj) => {
              const margin = Number(proj.profitMarginPct);
              return (
                <tr key={proj.projectId} className="hover:bg-slate-50">
                  <td className="p-4 font-semibold text-slate-900">{proj.projectName}</td>
                  <td className="p-4">{Number(proj.contractValueLyd).toLocaleString()} د.ل</td>
                  <td className="p-4 text-emerald-700">{Number(proj.totalRevenueLyd).toLocaleString()} د.ل</td>
                  <td className="p-4 text-amber-700">{Number(proj.totalExpensesLyd).toLocaleString()} د.ل</td>
                  <td className="p-4 font-bold text-slate-900">{Number(proj.netProfitLyd).toLocaleString()} د.ل</td>
                  <td className="p-4">
                    <span
                      className={`px-3 py-1 rounded-full text-sm font-medium ${
                        margin >= 15 ? 'bg-emerald-100 text-emerald-800' : 'bg-red-100 text-red-800'
                      }`}
                    >
                      {proj.profitMarginPct}%
                    </span>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
};
