import { useState, useEffect } from "react";
import api, { errorText } from "./api";

// Cancel the old request if the user switches categories or leaves the page.
export default function useData(path) {
  const [result, setResult] = useState({});
  const [version, setVersion] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    api
      .get(path, { signal: controller.signal })
      .then(({ data }) => {
        if (!controller.signal.aborted) setResult({ path, version, data });
      })
      .catch((error) => {
        if (!controller.signal.aborted)
          setResult({
            path,
            version,
            error: errorText(error),
            login:
              error.response?.status === 401 ||
              error.response?.status === 403,
          });
      });
    return () => controller.abort();
  }, [path, version]);
  const current = result.path === path && result.version === version;
  return {
    ...(current ? result : {}),
    loading: !current,
    reload: () => setVersion((v) => v + 1),
  };
}
