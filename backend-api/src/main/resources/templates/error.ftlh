<#import "/layout.ftlh" as l>
<@l.page title="Something went wrong">

  <section class="page-section">
    <div class="container section-heading">
      <#if (status!0) == 404>
        <h1>Page not found</h1>
        <p>We couldn't find what you were looking for. It may have been moved or deleted.</p>
      <#else>
        <h1>Something went wrong</h1>
        <p>We couldn't complete that request. Please try again in a moment.</p>
      </#if>
      <p><a href="/" class="btn btn-primary">Back to home</a></p>
    </div>
  </section>

</@l.page>
