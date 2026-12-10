<#import "layout.ftlh" as layout>
<@layout.page title=(cook.name!'Cook')>

  <section class="hero page-section tight">
    <div class="container">
      <h1>${cook.name!'Unnamed cook'}</h1>
      <p><#if cook.cuisine?has_content>${cook.cuisine} cooking</#if><#if cook.rating??> &middot; &#9733; ${cook.rating?string("0.0")}<#else> &middot; New on MealShare</#if></p>
    </div>
  </section>

  <section class="page-section">
    <div class="container">
      <div class="card">

        <div class="photo-block chef" style="margin-bottom:16px;">
          <#if cook.imageUrl?has_content>
            <img src="${cook.imageUrl}" alt="${cook.name!''}">
          <#else>
            <span style="color:#fff;">${(cook.name!'?')?substring(0, 1)}</span>
          </#if>
        </div>

        <#if cook.description?has_content>
          <p>${cook.description}</p>
        </#if>

        <div class="tag-row">
          <#if cook.cuisine?has_content><span class="tag">${cook.cuisine}</span></#if>
          <#list (cook.dietaryOptions)![] as d><span class="tag">${d}</span></#list>
        </div>

        <#if cook.joinedDate??>
          <p style="color:var(--color-text-muted); font-size:0.9rem;">Cooking on MealShare since ${cook.joinedDate}</p>
        </#if>
      </div>

      <#-- Meal plans: shown once the page controller adds a "plans" list to the model -->
      <#if plans??>
        <h2 style="margin-top:32px;">Meal plans</h2>
        <#if plans?size == 0>
          <p>This cook has not published any meal plans yet.</p>
        <#else>
          <div class="grid grid-2">
            <#list plans as plan>
              <div class="card">
                <h3>${plan.name}</h3>
                <p style="font-weight:700; color:var(--color-primary); margin:0;">&#36;${plan.price?string("0.00")} per delivery &middot; ${plan.frequency.label}</p>
                <p style="margin:4px 0;">${plan.mealsPerDelivery} meals per delivery</p>
                <#if plan.description?has_content><p style="color:var(--color-text-muted);">${plan.description}</p></#if>
                <div class="tag-row">
                  <#list plan.dietaryOptions as d><span class="tag">${d}</span></#list>
                </div>
              </div>
            </#list>
          </div>
        </#if>
      </#if>

      <p style="margin-top:24px;"><a href="/browse-cooks">&larr; Back to all cooks</a></p>
    </div>
  </section>

</@layout.page>
