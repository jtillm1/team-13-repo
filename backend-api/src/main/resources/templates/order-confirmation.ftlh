<#import "layout.ftlh" as layout>
<@layout.page title="Confirmed">

  <section class="page-section">
    <div class="container">
      <div class="card confirm-box">
        <div class="confirm-icon">&#10003;</div>
        <h1>${confirmationTitle!'Confirmed!'}</h1>
        <p style="color:var(--color-text-muted);">${confirmationText!''}</p>
        <#if customerId??>
          <a href="/customers/${customerId?c}" class="btn btn-primary">View on My Dashboard</a>
        <#else>
          <a href="/" class="btn btn-primary">Back to Home</a>
        </#if>
      </div>
    </div>
  </section>

</@layout.page>