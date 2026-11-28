import React from 'react';
import { ApolloProvider } from '@apollo/client';
import { apolloClient } from './apollo/client';
import { ExecutiveFinancialDashboard } from './modules/executive/ExecutiveFinancialDashboard';

export const App: React.FC = () => {
  return (
    <ApolloProvider client={apolloClient}>
      <ExecutiveFinancialDashboard />
    </ApolloProvider>
  );
};

export default App;
