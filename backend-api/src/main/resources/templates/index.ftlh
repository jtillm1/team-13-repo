<#import "/layout.ftlh" as l>
<@l.page title="MealShare">

  <section class="hero page-section">
    <div class="container">
      <h1>MealShare</h1>
      <p>Order home-cooked meals and meal plans from local cooks who match your cuisine and dietary preferences.</p>
      <div style="display:flex; gap:12px; margin-top: 20px; flex-wrap: wrap;">
        <a href="/provider/register" class="btn btn-accent">Sign Up as a Cook</a>
        <a href="/provider/login" class="btn btn-outline-light">Cook Log In</a>
      </div>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h2>Meet our cooks</h2>
        <p>Home cooks and caterers who have joined MealShare.</p>
      </div>

      <#if cooks?has_content>
        <div class="grid grid-3">
          <#list cooks as cook>
            <div class="card preview-card">
              <div class="photo-block chef">${cook.name?trim?substring(0, 1)?upper_case}</div>
              <h4>${cook.name}</h4>
              <span class="rating"><#if cook.rating??>&#9733; ${cook.rating?string("0.0")}<#else>New</#if></span>
              <#if cook.description?has_content>
                <p style="color: var(--color-text-muted);">${cook.description}</p>
              </#if>
              <div class="tag-row">
                <#list cook.cuisineTags as tag>
                  <span class="tag">${tag}</span>
                </#list>
              </div>
            </div>
          </#list>
        </div>
      <#else>
        <p>No cooks have signed up yet. <a href="/provider/register">Be the first.</a></p>
      </#if>
    </div>
  </section>

</@l.page>
